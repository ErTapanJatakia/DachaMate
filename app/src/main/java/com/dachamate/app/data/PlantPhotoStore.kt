package com.dachamate.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.util.UUID

object PlantPhotoRules {
    fun normalizeFileName(value: String): String {
        val clean = value.trim()
        return clean.takeIf {
            it.length in 1..120 && it.matches(Regex("[A-Za-z0-9._-]+")) && it != "." && it != ".."
        } ?: ""
    }
}

/** Copies selected photos into app-private storage so the journal works offline. */
object PlantPhotoStore {
    private const val DIRECTORY = "plant-photos"
    private const val MAX_BYTES = 10L * 1024L * 1024L

    fun copyToAppStorage(context: Context, uri: Uri, plantId: String): String? {
        val safeId = plantId.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.take(60)
        if (safeId.isBlank()) return null
        val directory = File(context.filesDir, DIRECTORY)
        if (!directory.exists() && !directory.mkdirs()) return null
        val fileName = "$safeId-${UUID.randomUUID()}.img"
        val destination = File(directory, fileName)
        return runCatching {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { source ->
                destination.outputStream().use { target ->
                    val buffer = ByteArray(8192)
                    var total = 0L
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        require(total <= MAX_BYTES) { "Plant photo exceeds 10 MB" }
                        target.write(buffer, 0, read)
                    }
                }
            }
            fileName
        }.getOrElse {
            destination.delete()
            null
        }
    }

    fun loadBitmap(context: Context, fileName: String): Bitmap? {
        val file = resolve(context, fileName) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1200 || bounds.outHeight / sampleSize > 1200) {
            sampleSize *= 2
        }
        return BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sampleSize },
        )
    }

    fun resolve(context: Context, fileName: String): File? {
        val safeName = PlantPhotoRules.normalizeFileName(fileName)
        if (safeName.isBlank()) return null
        val directory = File(context.filesDir, DIRECTORY).canonicalFile
        val file = File(directory, safeName).canonicalFile
        if (file.parentFile != directory || !file.isFile) return null
        return file
    }
}
