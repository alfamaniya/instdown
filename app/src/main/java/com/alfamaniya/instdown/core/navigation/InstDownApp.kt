package com.alfamaniya.instdown.core.navigation

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.alfamaniya.instdown.R
import com.alfamaniya.instdown.core.designsystem.AppThemeMode
import com.alfamaniya.instdown.core.designsystem.InstDownTheme
import com.alfamaniya.instdown.core.navigation.components.InstDownBottomBar
import com.alfamaniya.instdown.data.download.DirectHttpDownloadRepository
import com.alfamaniya.instdown.data.storage.MediaStorePublisher
import com.alfamaniya.instdown.domain.download.DownloadError
import com.alfamaniya.instdown.domain.download.DownloadProgress
import com.alfamaniya.instdown.domain.download.DownloadRepository
import com.alfamaniya.instdown.domain.download.DownloadRequest
import com.alfamaniya.instdown.domain.download.DownloadHandle
import com.alfamaniya.instdown.feature.downloads.DownloadsScreen
import com.alfamaniya.instdown.feature.home.HomeScreen
import com.alfamaniya.instdown.feature.settings.SettingsScreen
import java.io.File
import java.util.concurrent.Executors

private enum class AppDestination { HOME, DOWNLOADS, SETTINGS }

@Composable
fun InstDownApp() {
    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    var themeName by rememberSaveable { mutableStateOf(AppThemeMode.SYSTEM.name) }
    val theme = AppThemeMode.valueOf(themeName)
    val context = LocalContext.current
    val downloadRepository = remember(context) { DirectHttpDownloadRepository(context) }
    val mediaStorePublisher = remember(context) { MediaStorePublisher(context) }
    val storageExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var downloadUrl by remember { mutableStateOf("") }
    var downloadStatus by remember { mutableStateOf("idle") }
    var downloadProgress by remember { mutableStateOf<DownloadProgress?>(null) }
    var downloadedFile by remember { mutableStateOf<File?>(null) }
    var publicMediaUri by remember { mutableStateOf<Uri?>(null) }
    var publicMediaMimeType by remember { mutableStateOf<String?>(null) }
    var downloadError by remember { mutableStateOf<DownloadError?>(null) }
    var downloadHandle by remember { mutableStateOf<DownloadHandle?>(null) }

    LaunchedEffect(mediaStorePublisher) {
        storageExecutor.execute {
            mediaStorePublisher.migrateExistingDownloads(File(context.filesDir, "downloads"))
        }
    }

    fun startDownload(url: String) {
        downloadHandle?.cancel()
        downloadUrl = url.trim()
        downloadProgress = null
        downloadedFile = null
        publicMediaUri = null
        publicMediaMimeType = null
        downloadError = null
        downloadStatus = "downloading"
        downloadHandle = downloadRepository.download(
            DownloadRequest(url = downloadUrl),
            object : DownloadRepository.Listener {
                override fun onProgress(progress: DownloadProgress) {
                    downloadProgress = progress
                }

                override fun onSuccess(file: File, contentType: String?) {
                    downloadHandle = null
                    downloadedFile = file
                    downloadStatus = "saving"
                    storageExecutor.execute {
                        try {
                            val published = mediaStorePublisher.publish(file, contentType)
                            mainHandler.post {
                                publicMediaUri = published.uri
                                publicMediaMimeType = published.mimeType
                                downloadStatus = "complete"
                            }
                        } catch (_: Exception) {
                            mainHandler.post {
                                // Keep the completed file in private storage if publishing fails.
                                downloadStatus = "complete_private"
                            }
                        }
                    }
                }

                override fun onFailure(error: DownloadError) {
                    downloadError = error
                    downloadStatus = if (error is DownloadError.Cancelled) "cancelled" else "failed"
                    downloadHandle = null
                }
            }
        )
        destination = AppDestination.DOWNLOADS.name
    }

    fun openDownloadedMedia() {
        val uri = publicMediaUri ?: return
        val mimeType = publicMediaMimeType ?: "*/*"
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(viewIntent, context.getString(R.string.action_open_file)))
    }

    InstDownTheme(theme, isSystemInDarkTheme()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = { InstDownBottomBar(destination) { destination = it } }
        ) { padding ->
            when (AppDestination.valueOf(destination)) {
                AppDestination.HOME -> HomeScreen(padding, ::startDownload)
                AppDestination.DOWNLOADS -> DownloadsScreen(
                    contentPadding = padding,
                    status = downloadStatus,
                    progress = downloadProgress,
                    file = downloadedFile,
                    errorMessage = downloadError?.message,
                    onCancel = { downloadHandle?.cancel() },
                    onRetry = { startDownload(downloadUrl) },
                    onOpen = ::openDownloadedMedia
                )
                AppDestination.SETTINGS -> SettingsScreen(padding, theme) { themeName = it.name }
            }
        }
    }
}
