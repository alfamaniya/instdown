package com.alfamaniya.instdown.domain.download

data class DownloadProgress(
    val downloadedBytes: Long,
    val totalBytes: Long?
) {
    val percent: Int?
        get() = totalBytes
            ?.takeIf { it > 0L }
            ?.let { ((downloadedBytes * 100L) / it).toInt().coerceIn(0, 100) }
}
