package com.alfamaniya.instdown.data.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File

data class PublishedMedia(
    val uri: Uri,
    val mimeType: String
)

/**
 * Publishes a completed app-private download into Android's shared media
 * collection so it is visible to gallery and file-manager apps.
 */
class MediaStorePublisher(context: Context) {
    private val resolver = context.applicationContext.contentResolver

    fun migrateExistingDownloads(directory: File) {
        directory.listFiles()
            ?.filter { it.isFile && it.length() > 0L && !it.name.startsWith(".") }
            ?.forEach { file ->
                runCatching { publish(file, null) }
            }
    }

    fun publish(source: File, responseMimeType: String?): PublishedMedia {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "Public media publishing requires Android 10 or newer."
        }
        check(source.isFile && source.length() > 0L) {
            "The completed download file is missing or empty."
        }

        val mimeType = resolveMimeType(source, responseMimeType)
        val (collection, relativePath) = when {
            mimeType.startsWith("video/") ->
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI to
                    "${Environment.DIRECTORY_MOVIES}/InstDown"
            mimeType.startsWith("image/") ->
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI to
                    "${Environment.DIRECTORY_PICTURES}/InstDown"
            mimeType.startsWith("audio/") ->
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI to
                    "${Environment.DIRECTORY_MUSIC}/InstDown"
            else ->
                MediaStore.Downloads.EXTERNAL_CONTENT_URI to
                    "${Environment.DIRECTORY_DOWNLOADS}/InstDown"
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, source.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val destination = resolver.insert(collection, values)
            ?: error("Android could not create the public media entry.")

        try {
            resolver.openOutputStream(destination, "w")?.use { output ->
                source.inputStream().buffered().use { input ->
                    input.copyTo(output)
                }
            } ?: error("Android could not open the public media file.")

            val publishedValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            check(resolver.update(destination, publishedValues, null, null) > 0) {
                "Android could not finish publishing the media file."
            }
            source.delete()
            return PublishedMedia(destination, mimeType)
        } catch (error: Exception) {
            resolver.delete(destination, null, null)
            throw error
        }
    }

    private fun resolveMimeType(file: File, responseMimeType: String?): String {
        val responseType = responseMimeType
            ?.substringBefore(';')
            ?.trim()
            ?.lowercase()
            ?.takeIf { it.contains('/') && it != "application/octet-stream" }
        if (responseType != null) return responseType

        val extension = file.extension.lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: "application/octet-stream"
    }
}
