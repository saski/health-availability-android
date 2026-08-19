package com.example.export

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.example.data.model.DayAvailabilityReport
import java.time.Instant

class DailyContextExportRepository(private val context: Context) {
    private val preferences = context.getSharedPreferences("daily_context_export", Context.MODE_PRIVATE)
    private val folderKey = "document_tree_uri"

    fun isConfigured(): Boolean = configuredUri() != null

    fun saveFolder(uri: Uri, grantedFlags: Int): Result<Unit> = runCatching {
        val needed = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        val granted = grantedFlags and needed
        check(granted == needed) { "Android no concedió acceso de lectura y escritura a la carpeta" }
        context.contentResolver.takePersistableUriPermission(uri, granted)
        preferences.edit().putString(folderKey, uri.toString()).apply()
    }

    fun export(report: DayAvailabilityReport, generatedAt: Instant): Result<String> = runCatching {
        val treeUri = configuredUri() ?: error("Elige primero la carpeta Health context")
        val tree = DocumentFile.fromTreeUri(context, treeUri) ?: error("La carpeta elegida ya no está disponible")
        val fileName = DailyContextMarkdownRenderer.fileName(report)
        val file = tree.findFile(fileName)
            ?: tree.createFile("text/markdown", fileName)
            ?: error("No se pudo crear $fileName")
        context.contentResolver.openOutputStream(file.uri, "wt")?.bufferedWriter()?.use {
            it.write(DailyContextMarkdownRenderer.render(report, generatedAt))
        } ?: error("No se pudo escribir $fileName")
        fileName
    }

    private fun configuredUri(): Uri? = preferences.getString(folderKey, null)?.let(Uri::parse)
}
