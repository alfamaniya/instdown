package com.alfamaniya.instdown.data.download

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.alfamaniya.instdown.domain.download.DownloadError
import com.alfamaniya.instdown.domain.download.DownloadHandle
import com.alfamaniya.instdown.domain.download.DownloadProgress
import com.alfamaniya.instdown.domain.download.DownloadRepository
import com.alfamaniya.instdown.domain.download.DownloadRequest
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class DirectHttpDownloadRepository(
    context: Context
) : DownloadRepository {
    private val appContext = context.applicationContext
    private val executor: ExecutorService = Executors.newCachedThreadPool()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun download(
        request: DownloadRequest,
        listener: DownloadRepository.Listener
    ): DownloadHandle {
        val handle = ActiveDownload()
        executor.execute {
            runDownload(request, listener, handle)
        }
        return handle
    }

    private fun runDownload(
        request: DownloadRequest,
        listener: DownloadRepository.Listener,
        handle: ActiveDownload
    ) {
        val uri = try {
            URI(request.url.trim()).also {
                require(it.scheme.equals("https", true))
                require(!it.host.isNullOrBlank())
            }
        } catch (_: Exception) {
            postFailure(listener, DownloadError.InvalidUrl())
            return
        }

        val directory = File(appContext.filesDir, DOWNLOAD_DIRECTORY)
        if (!directory.exists() && !directory.mkdirs()) {
            postFailure(listener, DownloadError.Storage())
            return
        }

        var lastError: DownloadError = DownloadError.Network(IOException("No attempt completed."))
        for (attempt in 1..request.maxAttempts) {
            if (handle.isCancelled()) {
                postFailure(listener, DownloadError.Cancelled())
                return
            }

            val temporaryFile = File(directory, ".${UUID.randomUUID()}.part")
            var connection: HttpURLConnection? = null
            try {
                connection = URL(uri.toASCIIString()).openConnection() as HttpURLConnection
                handle.connection = connection
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.instanceFollowRedirects = true
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", USER_AGENT)
                connection.connect()

                val status = connection.responseCode
                if (status !in 200..299) {
                    if (status >= 500 && attempt < request.maxAttempts) {
                        lastError = DownloadError.HttpStatus(status)
                        temporaryFile.delete()
                        Thread.sleep(RETRY_DELAY_MS * attempt)
                        continue
                    }
                    throw DownloadError.HttpStatus(status)
                }

                val responseType = connection.contentType?.substringBefore(';')?.trim()?.lowercase()
                val extensionType = android.webkit.MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(uri.path.substringAfterLast('.', "").lowercase())
                val effectiveType = responseType?.takeIf { it.contains("/") && it != "application/octet-stream" }
                    ?: extensionType
                if (effectiveType == null ||
                    !(effectiveType.startsWith("video/") || effectiveType.startsWith("image/") || effectiveType.startsWith("audio/"))
                ) {
                    throw DownloadError.UnsupportedContent(responseType)
                }

                val totalBytes = connection.contentLengthLong.takeIf { it >= 0L }
                if (totalBytes != null && totalBytes > request.maxBytes) {
                    throw DownloadError.FileTooLarge()
                }

                var downloadedBytes = 0L
                connection.inputStream.use { input ->
                    temporaryFile.outputStream().buffered().use { output ->
                        val buffer = ByteArray(BUFFER_SIZE)
                        while (true) {
                            if (handle.isCancelled()) throw DownloadError.Cancelled()
                            val count = input.read(buffer)
                            if (count < 0) break
                            downloadedBytes += count
                            if (downloadedBytes > request.maxBytes) {
                                throw DownloadError.FileTooLarge()
                            }
                            output.write(buffer, 0, count)
                            postProgress(
                                listener,
                                DownloadProgress(downloadedBytes, totalBytes)
                            )
                        }
                    }
                }

                if (handle.isCancelled()) throw DownloadError.Cancelled()
                val finalFile = uniqueDestination(directory, safeFileName(request.fileName, uri.path))
                if (!temporaryFile.renameTo(finalFile)) {
                    throw DownloadError.Storage()
                }
                postSuccess(listener, finalFile, connection?.contentType)
                return
            } catch (error: DownloadError) {
                temporaryFile.delete()
                if (error is DownloadError.Cancelled || error is DownloadError.FileTooLarge ||
                    error is DownloadError.Storage || error is DownloadError.HttpStatus ||
                    error is DownloadError.UnsupportedContent
                ) {
                    postFailure(listener, error)
                    return
                }
                lastError = error
            } catch (error: Exception) {
                temporaryFile.delete()
                if (handle.isCancelled()) {
                    postFailure(listener, DownloadError.Cancelled())
                    return
                }
                lastError = DownloadError.Network(error)
            } finally {
                handle.connection = null
                connection?.disconnect()
            }

            if (attempt < request.maxAttempts) {
                try {
                    Thread.sleep(RETRY_DELAY_MS * attempt)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    postFailure(listener, DownloadError.Cancelled())
                    return
                }
            }
        }
        postFailure(listener, lastError)
    }

    private fun safeFileName(requested: String?, path: String?): String {
        val candidate = requested?.takeIf { it.isNotBlank() }
            ?: path?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: DEFAULT_FILE_NAME
        val cleaned = candidate
            .replace(Regex("[^A-Za-z0-9._() -]"), "_")
            .trim()
            .trimStart('.')
            .take(120)
        return cleaned.ifBlank { DEFAULT_FILE_NAME }
    }

    private fun uniqueDestination(directory: File, name: String): File {
        val base = name.substringBeforeLast('.', name)
        val extension = name.substringAfterLast('.', "").let {
            if (it.isBlank() || it == name) "" else ".$it"
        }
        var candidate = File(directory, name)
        var index = 1
        while (candidate.exists()) {
            candidate = File(directory, "$base ($index)$extension")
            index++
        }
        return candidate
    }

    private fun postProgress(listener: DownloadRepository.Listener, progress: DownloadProgress) {
        mainHandler.post { listener.onProgress(progress) }
    }

    private fun postSuccess(
        listener: DownloadRepository.Listener,
        file: File,
        contentType: String?
    ) {
        mainHandler.post { listener.onSuccess(file, contentType) }
    }

    private fun postFailure(listener: DownloadRepository.Listener, error: DownloadError) {
        mainHandler.post { listener.onFailure(error) }
    }

    private class ActiveDownload : DownloadHandle {
        private val cancelled = AtomicBoolean(false)
        @Volatile var connection: HttpURLConnection? = null

        override fun cancel() {
            cancelled.set(true)
            connection?.disconnect()
        }

        fun isCancelled(): Boolean = cancelled.get()
    }

    private companion object {
        const val DOWNLOAD_DIRECTORY = "downloads"
        const val DEFAULT_FILE_NAME = "download"
        const val USER_AGENT = "InstDown/0.1 (Android)"
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 30_000
        const val RETRY_DELAY_MS = 750L
        const val BUFFER_SIZE = 64 * 1024
    }
}
