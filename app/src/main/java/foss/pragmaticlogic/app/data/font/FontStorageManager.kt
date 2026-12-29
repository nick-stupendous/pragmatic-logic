package foss.pragmaticlogic.app.data.font

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID

sealed interface FontImportResult {
    data class Success(val label: String, val fileName: String) : FontImportResult
    data class Error(val reason: String) : FontImportResult
}

class FontStorageManager(context: Context) {
    private val appContext = context.applicationContext
    private val fontsDir = File(appContext.filesDir, "fonts").apply { mkdirs() }

    fun importFromUri(uri: Uri, label: String? = null): FontImportResult {
        val rawName = label?.takeIf { it.isNotBlank() } ?: queryDisplayName(uri) ?: "Custom Font"
        val cleanLabel = rawName.substringBeforeLast('.').ifBlank { "Custom Font" }
        val ext = rawName.substringAfterLast('.', "ttf").lowercase().let {
            if (it == "otf" || it == "ttf") it else "ttf"
        }
        val targetName = "font_${UUID.randomUUID().toString().replace("-", "").take(12)}.$ext"
        val tempFile = File(fontsDir, "$targetName.tmp")
        val finalFile = File(fontsDir, targetName)

        return try {
            val stream = appContext.contentResolver.openInputStream(uri)
                ?: return FontImportResult.Error("Could not open selected font file.")
            stream.use { input ->
                tempFile.outputStream().use { output -> input.copyTo(output) }
            }
            if (tempFile.length() == 0L) {
                tempFile.delete()
                return FontImportResult.Error("Selected file is empty.")
            }
            val parsed = runCatching { Typeface.createFromFile(tempFile) }.getOrNull()
            if (parsed == null) {
                tempFile.delete()
                return FontImportResult.Error("Unsupported or invalid .ttf / .otf font.")
            }
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }
            FontImportResult.Success(label = cleanLabel, fileName = targetName)
        } catch (t: Throwable) {
            tempFile.delete()
            FontImportResult.Error(t.message ?: "Failed to import font.")
        }
    }

    fun fileFor(fileName: String?): File? {
        if (fileName.isNullOrBlank()) return null
        val root = runCatching { fontsDir.canonicalFile }.getOrNull() ?: return null
        val candidate = runCatching { File(fontsDir, fileName).canonicalFile }.getOrNull() ?: return null
        if (candidate.parentFile != root || !candidate.isFile) return null
        return candidate
    }

    fun remove(fileName: String): Boolean {
        val file = fileFor(fileName) ?: return false
        return file.delete()
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull()
    }
}
