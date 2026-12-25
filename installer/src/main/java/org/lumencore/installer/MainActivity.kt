package org.lumencore.installer

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.DateFormat
import java.util.Date
import org.lumencore.installer.lcp.LcpArchiveInspector

class MainActivity : Activity() {
    private lateinit var reportView: TextView
    private lateinit var lcpResultView: TextView
    private var selectedTree: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshReport()
    }

    private fun buildScreen() {
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(24))
            setBackgroundColor(0xFFF5F7FA.toInt())
        }
        content.addView(TextView(this).apply {
            text = "LUMEN CORE"
            textSize = 25f
            setTextColor(0xFF17243A.toInt())
        })
        content.addView(TextView(this).apply {
            text = "Instalador · Diagnóstico inicial"
            textSize = 15f
            setTextColor(0xFF53647A.toInt())
            setPadding(0, dp(4), 0, dp(18))
        })
        content.addView(TextView(this).apply {
            text = "Versión 0.3.0 — Solo lectura\nEsta versión no modifica particiones, no necesita root y no instala sistemas operativos."
            textSize = 14f
            setTextColor(0xFF24523C.toInt())
            setBackgroundColor(0xFFE2F2E9.toInt())
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }, matchWidth())
        content.addView(TextView(this).apply {
            text = "INFORMACIÓN DEL DISPOSITIVO"
            textSize = 13f
            setTextColor(0xFF52647A.toInt())
            setPadding(0, dp(22), 0, dp(8))
        })
        reportView = TextView(this).apply {
            textSize = 14f
            setTextColor(0xFF1F2D40.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        content.addView(reportView, matchWidth())
        content.addView(TextView(this).apply {
            text = "INSPECCIÓN DE PAQUETES LCP"
            textSize = 13f
            setTextColor(0xFF52647A.toInt())
            setPadding(0, dp(22), 0, dp(8))
        })
        lcpResultView = TextView(this).apply {
            text = "Aún no se ha inspeccionado ningún paquete."
            textSize = 14f
            setTextColor(0xFF1F2D40.toInt())
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        content.addView(lcpResultView, matchWidth())
        content.addView(Button(this).apply {
            text = "Seleccionar paquete .lcp"
            setOnClickListener { openLcpPicker() }
        }, buttonParams())
        content.addView(Button(this).apply {
            text = "Seleccionar tarjeta SD o carpeta"
            setOnClickListener { openStoragePicker() }
        }, buttonParams())
        content.addView(Button(this).apply {
            text = "Exportar diagnóstico"
            setOnClickListener { exportReport() }
        }, buttonParams())
        content.addView(TextView(this).apply {
            text = "Lumen Core · Código abierto · Sin anuncios integrados"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(0xFF718096.toInt())
            setPadding(0, dp(20), 0, 0)
        }, matchWidth())
        setContentView(ScrollView(this).apply { addView(content) })
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun buttonParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = (10 * resources.displayMetrics.density).toInt() }

    private fun openStoragePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_STORAGE)
    }

    @Deprecated("Platform callback retained for compatibility with the minimal prototype")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_STORAGE && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            selectedTree = uri
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            Toast.makeText(this, "Carpeta seleccionada", Toast.LENGTH_SHORT).show()
            refreshReport()
        } else if (requestCode == REQUEST_EXPORT && resultCode == RESULT_OK) {
            data?.data?.let { saveReport(it) }
        } else if (requestCode == REQUEST_LCP && resultCode == RESULT_OK) {
            data?.data?.let { inspectLcp(it) }
        }
    }

    private fun openLcpPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_LCP)
    }

    private fun inspectLcp(uri: Uri) {
        try {
            val stream = contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el paquete")
            val result = LcpArchiveInspector.inspect(stream)
            val manifest = result.manifest?.let {
                "Paquete: ${it.name}\nID: ${it.packageId}\nVersión: ${it.version}\nTipo: ${it.type}\nABI: ${it.architectures.joinToString()}"
            } ?: "Manifiesto: no válido"
            val errors = if (result.errors.isEmpty()) "Sin errores estructurales"
                else result.errors.joinToString(separator = "\n") { "• $it" }
            lcpResultView.text = listOf(
                if (result.isStructurallyValid) "ESTRUCTURA: CORRECTA" else "ESTRUCTURA: RECHAZADA",
                manifest,
                "Archivos payload: ${result.payloadFiles}\nTamaño total: ${result.totalPayloadBytes} bytes",
                "Archivo de firma presente: ${if (result.signatureFilePresent) "Sí" else "No"}",
                "Validaciones:\n$errors",
                result.notices.joinToString(separator = "\n")
            ).joinToString(separator = "\n\n")
        } catch (error: Exception) {
            lcpResultView.text = "No se pudo inspeccionar el paquete: ${error.message ?: "error desconocido"}"
        }
    }

    private fun refreshReport() {
        reportView.text = buildReport()
    }

    private fun buildReport(): String {
        val abi = Build.SUPPORTED_ABIS?.joinToString() ?: "No disponible"
        val storage = if (selectedTree == null) "Aún no seleccionada"
            else "Carpeta autorizada (acceso concedido por el usuario)"
        return """
            Fabricante: ${Build.MANUFACTURER}
            Modelo: ${Build.MODEL}
            Dispositivo: ${Build.DEVICE}
            Producto: ${Build.PRODUCT}
            Placa: ${Build.BOARD}
            Hardware: ${Build.HARDWARE}
            ABI: $abi
            Android: ${Build.VERSION.RELEASE}
            API: ${Build.VERSION.SDK_INT}
            Huella: ${Build.FINGERPRINT}

            Almacenamiento:
            $storage

            Nota: información de solo lectura expuesta por Android.
        """.trimIndent()
    }

    private fun exportReport() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "lumen-diagnostic.txt")
        }
        startActivityForResult(intent, REQUEST_EXPORT)
    }

    private fun saveReport(uri: Uri) {
        try {
            contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write("Lumen Core - Informe de diagnóstico\n")
                writer.write("Fecha: ${DateFormat.getDateTimeInstance().format(Date())}\n\n")
                writer.write(buildReport())
            } ?: throw IllegalStateException("No se pudo abrir el archivo")
            Toast.makeText(this, "Informe exportado", Toast.LENGTH_LONG).show()
        } catch (error: Exception) {
            Toast.makeText(this, "Error al exportar: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        private const val REQUEST_STORAGE = 1001
        private const val REQUEST_EXPORT = 1002
        private const val REQUEST_LCP = 1003
    }
}
