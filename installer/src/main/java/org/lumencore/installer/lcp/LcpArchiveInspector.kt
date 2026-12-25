package org.lumencore.installer.lcp

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

data class PayloadRecord(val path: String, val size: Long, val sha256: String)

data class LcpInspection(
    val manifest: LcpManifest?,
    val payloadFiles: Int,
    val totalPayloadBytes: Long,
    val signatureFilePresent: Boolean,
    val errors: List<String>,
    val notices: List<String>
) {
    val isStructurallyValid: Boolean get() = manifest != null && errors.isEmpty()
}

object LcpArchiveInspector {
    private const val MAX_ENTRIES = 256
    private const val MAX_MANIFEST_BYTES = 256 * 1024
    private const val MAX_INVENTORY_BYTES = 1024 * 1024
    private const val MAX_TOTAL_UNCOMPRESSED = 256L * 1024L * 1024L
    private const val MAX_SINGLE_PAYLOAD = 128L * 1024L * 1024L

    fun inspect(input: InputStream): LcpInspection {
        val errors = mutableListOf<String>()
        val notices = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        val payload = linkedMapOf<String, PayloadRecord>()
        var manifestText: String? = null
        var inventoryText: String? = null
        var signaturePresent = false
        var totalBytes = 0L
        var entries = 0

        try {
            ZipInputStream(input).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    entries++
                    if (entries > MAX_ENTRIES) {
                        errors += "El paquete supera el límite de $MAX_ENTRIES entradas"
                        break
                    }

                    val path = entry.name
                    if (!isSafePath(path)) {
                        errors += "Ruta insegura dentro del paquete: $path"
                        zip.closeEntry()
                        continue
                    }
                    if (!seen.add(path)) {
                        errors += "Entrada duplicada: $path"
                        zip.closeEntry()
                        continue
                    }
                    if (entry.isDirectory) {
                        zip.closeEntry()
                        continue
                    }

                    val isManifest = path == "manifest.json"
                    val isInventory = path == "inventory.json"
                    val isSignature = path == "signatures/publisher.sig"
                    val isPayload = path.startsWith("payload/") && path.length > 8
                    if (!isManifest && !isInventory && !isSignature && !isPayload) {
                        errors += "Archivo fuera de la estructura LCP permitida: $path"
                        drain(zip)
                        zip.closeEntry()
                        continue
                    }

                    val maxForEntry = when {
                        isManifest -> MAX_MANIFEST_BYTES.toLong()
                        isInventory -> MAX_INVENTORY_BYTES.toLong()
                        isPayload -> MAX_SINGLE_PAYLOAD
                        else -> 64L * 1024L
                    }
                    val output = if (isManifest || isInventory) ByteArrayOutputStream() else null
                    val digest = if (isPayload) MessageDigest.getInstance("SHA-256") else null
                    var entryBytes = 0L
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        entryBytes += count
                        totalBytes += count
                        if (entryBytes > maxForEntry || totalBytes > MAX_TOTAL_UNCOMPRESSED) {
                            errors += "El paquete supera los límites de tamaño"
                            break
                        }
                        output?.write(buffer, 0, count)
                        digest?.update(buffer, 0, count)
                    }
                    if (entryBytes > maxForEntry || totalBytes > MAX_TOTAL_UNCOMPRESSED) {
                        zip.closeEntry()
                        break
                    }

                    when {
                        isManifest -> manifestText = output?.toString(Charsets.UTF_8.name())
                        isInventory -> inventoryText = output?.toString(Charsets.UTF_8.name())
                        isSignature -> signaturePresent = entryBytes > 0
                        isPayload -> payload[path] = PayloadRecord(path, entryBytes, digest!!.digest().toHex())
                    }
                    zip.closeEntry()
                }
            }
        } catch (error: Exception) {
            errors += "No se pudo leer el contenedor ZIP: " + (error.message ?: "error desconocido")
        }

        val manifestResult = manifestText?.let(LcpManifestValidator::validate)
        if (manifestText == null) errors += "Falta manifest.json"
        else if (manifestResult != null && !manifestResult.isValid) errors += manifestResult.errors

        if (inventoryText == null) errors += "Falta inventory.json"
        else validateInventory(inventoryText!!, payload, errors)

        if (!signaturePresent) errors += "Falta signatures/publisher.sig o está vacío"
        notices += "La firma del editor todavía no se verifica: el algoritmo y la canonicalización LCP siguen pendientes de definición."
        notices += "La inspección es de solo lectura; no instala paquetes ni modifica particiones."

        return LcpInspection(
            manifestResult?.manifest,
            payload.size,
            payload.values.sumOf { it.size },
            signaturePresent,
            errors.distinct(),
            notices
        )
    }

    private fun validateInventory(
        json: String,
        payload: Map<String, PayloadRecord>,
        errors: MutableList<String>
    ) {
        val inventory = try {
            JSONObject(json)
        } catch (_: Exception) {
            errors += "inventory.json no contiene JSON válido"
            return
        }
        val files = inventory.opt("files")
        if (files !is JSONArray) {
            errors += "inventory.json debe contener el arreglo files"
            return
        }

        val listed = linkedMapOf<String, PayloadRecord>()
        for (index in 0 until files.length()) {
            val item = files.optJSONObject(index)
            if (item == null) {
                errors += "Elemento inválido en inventory.json"
                continue
            }
            val path = item.optString("path")
            val size = item.optLong("size", -1L)
            val hash = item.optString("sha256").lowercase()
            if (!isSafePath(path) || !path.startsWith("payload/") ||
                size < 0 || !hash.matches(Regex("^[a-f0-9]{64}$"))
            ) {
                errors += "Registro de inventario inválido: $path"
                continue
            }
            if (listed.put(path, PayloadRecord(path, size, hash)) != null) {
                errors += "Ruta duplicada en inventory.json: $path"
            }
        }

        if (listed.keys != payload.keys) errors += "El inventario no coincide con los archivos payload presentes"
        for ((path, expected) in listed) {
            val actual = payload[path] ?: continue
            if (expected.size != actual.size) errors += "Tamaño incorrecto: $path"
            if (expected.sha256 != actual.sha256) errors += "SHA-256 incorrecto: $path"
        }
    }

    private fun isSafePath(path: String): Boolean {
        if (path.isBlank() || path.startsWith("/") || path.startsWith("\\") ||
            path.contains('\\') || path.contains('\u0000') || path.contains(':')
        ) return false
        return path.removeSuffix("/").split('/').all {
            it.isNotBlank() && it != "." && it != ".."
        }
    }

    private fun drain(input: InputStream) {
        val buffer = ByteArray(4096)
        while (input.read(buffer) >= 0) { }
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { byte -> "%02x".format(byte) }
}
