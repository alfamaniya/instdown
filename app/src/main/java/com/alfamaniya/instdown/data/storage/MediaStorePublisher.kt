package com.alfamaniya.instdown.data.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import java.io.File

data class PublishedMedia(
    val uri: Uri,
    val mimeType: String,
    val displayName: String,
    val locationLabel: String
)

class MediaStorePublisher(context: Context) {
    private val appContext = context.applicationContext
    private val resolver = appContext.contentResolver

    fun publish(source: File, responseMimeType: String?, customTreeUri: Uri?): PublishedMedia {
        check(source.isFile && source.length() > 0L) {
            "The completed download file is missing or empty."
        }
        val mimeType = resolveMimeType(source, responseMimeType)
        require(isSupportedMedia(mimeType)) {
            "The server response is not a supported media file (received $mimeType)."
        }

        if (customTreeUri != null) {
            return publishToSelectedFolder(source, mimeType, customTreeUri)
        }
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "Choose a public folder to save downloads on this Android version."
        }

        val (collection, relativePath) = when {
            mimeType.startsWith("video/") ->
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_MOVIES}/InstDown"
            mimeType.startsWith("image/") ->
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_PICTURES}/InstDown"
            mimeType.startsWith("audio/") ->
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_MUSIC}/InstDown"
            else -> MediaStore.Downloads.EXTERNAL_CONTENT_URI to "${Environment.DIRECTORY_DOWNLOADS}/InstDown"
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
            copyInto(source, destination)
            val completed = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            check(resolver.update(destination, completed, null, null) > 0) {
                "Android could not finish publishing the media file."
            }
            source.delete()
            return PublishedMedia(destination, mimeType, source.name, relativePath)
        } catch (error: Exception) {
            resolver.delete(destination, null, null)
            throw error
        }
    }

    private fun publishToSelectedFolder(source: File, mimeType: String, treeUri: Uri): PublishedMedia {
        val parentId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentId)
        val destination = DocumentsContract.createDocument(resolver, parentUri, mimeType, source.name)
            ?: error("The selected folder does not allow creating files.")
        try {
            copyInto(source, destination)
            source.delete()
            val folderPath = parentId.substringAfter(':').ifBlank { parentId }
            return PublishedMedia(destination, mimeType, source.name, folderPath)
        } catch (error: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, destination) }
            throw error
        }
    }

    private fun copyInto(source: File, destination: Uri) {
        resolver.openOutputStream(destination, "w")?.use { output ->
            source.inputStream().buffered().use { input -> input.copyTo(output) }
        } ?: error("Android could not open the destination file.")
    }

    fun queryDisplayName(uri: Uri): String? =
        resolver.query(uri, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }

    fun migrateExistingDownloads(directory: File) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        directory.listFiles()
            ?.filter { it.isFile && it.length() > 0L && !it.name.startsWith(".") }
            ?.forEach { file ->
                runCatching { publish(file, null, null) }
            }
    }

    private fun resolveMimeType(file: File, responseMimeType: String?): String {
        val responseType = responseMimeType?.substringBefore(';')?.trim()?.lowercase()
            ?.takeIf { it.contains('/') && it != "application/octet-stream" }
        if (responseType != null) return responseType
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(file.extension.lowercase())
            ?: "application/octet-stream"
    }

    private fun isSupportedMedia(mimeType: String): Boolean =
        mimeType.startsWith("video/") || mimeType.startsWith("image/") || mimeType.startsWith("audio/")

}
