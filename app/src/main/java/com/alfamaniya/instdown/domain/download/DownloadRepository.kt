package com.alfamaniya.instdown.domain.download

import java.io.File

interface DownloadRepository {
    fun download(
        request: DownloadRequest,
        listener: Listener
    ): DownloadHandle

    interface Listener {
        fun onProgress(progress: DownloadProgress)
        fun onSuccess(file: File, contentType: String?)
        fun onFailure(error: DownloadError)
    }
}

interface DownloadHandle {
    fun cancel()
}

sealed class DownloadError(message: String, cause: Throwable? = null) :
    Exception(message, cause) {
    class InvalidUrl : DownloadError("Only valid HTTP or HTTPS URLs are supported.")
    class HttpStatus(val statusCode: Int) :
        DownloadError("The server returned HTTP $statusCode.")
    class FileTooLarge : DownloadError("The file exceeds the configured size limit.")
    class Storage : DownloadError("The file could not be saved on this device.")
    class Network(cause: Throwable) :
        DownloadError("The download could not be completed.", cause)
    class Cancelled : DownloadError("The download was cancelled.")
}
