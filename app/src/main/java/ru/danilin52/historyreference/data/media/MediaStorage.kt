package ru.danilin52.historyreference.data.media

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID

object MediaStorage {

    fun createPhotoFile(context: Context): File {
        val directory = File(context.filesDir, "media").apply { mkdirs() }
        return File(directory, "photo_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg")
    }

    fun importImage(context: Context, source: Uri): String? {
        val target = createPhotoFile(context)
        return runCatching {
            context.contentResolver.openInputStream(source)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Не удалось открыть выбранное изображение")
            target.absolutePath
        }.getOrElse {
            target.delete()
            null
        }
    }

    fun fileProviderUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

    fun model(path: String?): Any? = when {
        path.isNullOrBlank() -> null
        path.startsWith("http://") ||
            path.startsWith("https://") ||
            path.startsWith("content://") ||
            path.startsWith("file://") ||
            path.startsWith("android.resource://") -> path
        else -> File(path)
    }

    fun delete(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            val root = context.filesDir.canonicalFile
            if (file.canonicalFile.path.startsWith(root.path + File.separator)) {
                file.delete()
            }
        }
    }
}
