package com.alfamaniya.instdown.domain.download

data class DownloadRequest(
    val url: String,
    val fileName: String? = null,
    val maxBytes: Long = DEFAULT_MAX_BYTES,
    val maxAttempts: Int = 2
) {
    init {
        require(maxBytes > 0) { "Maximum file size must be positive." }
        require(maxAttempts in 1..3) { "Attempts must be between 1 and 3." }
    }

    companion object {
        const val DEFAULT_MAX_BYTES = 512L * 1024L * 1024L
    }
}
