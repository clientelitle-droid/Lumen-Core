package org.lumencore.installer.lcp

import org.json.JSONArray
import org.json.JSONObject

data class LcpManifest(
    val packageId: String,
    val name: String,
    val version: String,
    val type: String,
    val minPlatform: String,
    val architectures: List<String>,
    val signatureRequired: Boolean
)

data class ManifestValidation(val manifest: LcpManifest?, val errors: List<String>) {
    val isValid: Boolean get() = manifest != null && errors.isEmpty()
}

object LcpManifestValidator {
    private val packageIdPattern = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")
    private val allowedTypes = setOf("LCP-APP", "LCP-SERVICE", "LCP-UPDATE", "LCP-OS")

    fun validate(json: String): ManifestValidation {
        val errors = mutableListOf<String>()
        val root = try {
            JSONObject(json)
        } catch (_: Exception) {
            return ManifestValidation(null, listOf("manifest.json no contiene JSON válido"))
        }

        fun requiredString(key: String): String {
            val value = root.opt(key)
            if (value !is String || value.isBlank()) {
                errors += "Campo obligatorio ausente o inválido: $key"
                return ""
            }
            return value
        }

        val format = requiredString("format")
        val formatVersion = requiredString("format_version")
        val packageId = requiredString("package_id")
        val name = requiredString("name")
        val version = requiredString("version")
        val type = requiredString("type")
        val minPlatform = requiredString("min_platform")

        if (format != "LCP") errors += "format debe ser LCP"
        if (formatVersion != "1.0") errors += "Versión LCP no compatible: $formatVersion"
        if (packageId.isNotEmpty() && !packageIdPattern.matches(packageId)) {
            errors += "package_id debe usar formato reverse-DNS"
        }
        if (type.isNotEmpty() && type !in allowedTypes) errors += "Tipo de paquete no reconocido"

        val architectureValue = root.opt("architectures")
        val architectures = mutableListOf<String>()
        if (architectureValue !is JSONArray || architectureValue.length() == 0) {
            errors += "architectures debe ser una lista no vacía"
        } else {
            for (index in 0 until architectureValue.length()) {
                val abi = architectureValue.opt(index)
                if (abi !is String || abi.isBlank()) errors += "architectures contiene un valor inválido"
                else architectures += abi
            }
        }

        val signatureRequired = root.opt("signature_required")
        if (signatureRequired !is Boolean || !signatureRequired) {
            errors += "signature_required debe ser true"
        }

        val publisher = root.opt("publisher")
        if (publisher !is JSONObject || publisher.optString("key_id").isBlank() ||
            publisher.optString("name").isBlank()
        ) errors += "publisher debe incluir key_id y name"

        if (errors.isNotEmpty()) return ManifestValidation(null, errors)
        return ManifestValidation(
            LcpManifest(packageId, name, version, type, minPlatform, architectures, true),
            emptyList()
        )
    }
}
