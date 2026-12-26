package com.alfamaniya.instdown.core.navigation

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.alfamaniya.instdown.R
import com.alfamaniya.instdown.core.designsystem.AppThemeMode
import com.alfamaniya.instdown.core.designsystem.InstDownTheme
import com.alfamaniya.instdown.core.navigation.components.InstDownBottomBar
import com.alfamaniya.instdown.data.download.DirectHttpDownloadRepository
import com.alfamaniya.instdown.data.storage.DownloadHistoryStore
import com.alfamaniya.instdown.data.storage.DownloadedMediaItem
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
    val preferences = remember(context) { context.getSharedPreferences("download_settings", 0) }
    val downloadRepository = remember(context) { DirectHttpDownloadRepository(context) }
    val mediaStorePublisher = remember(context) { MediaStorePublisher(context) }
    val historyStore = remember(context) { DownloadHistoryStore(context) }
    val storageExecutor = remember { Executors.newSingleThreadExecutor() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var selectedFolderUri by remember {
        mutableStateOf(preferences.getString(KEY_DOWNLOAD_FOLDER, null)?.let { Uri.parse(it) })
    }
    var downloadHistory by remember { mutableStateOf(historyStore.load()) }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            selectedFolderUri = uri
            preferences.edit().putString(KEY_DOWNLOAD_FOLDER, uri.toString()).apply()
        }
    }

    val defaultLocation = stringResource(R.string.settings_default_download_location_value)
    val selectedFolderPath = selectedFolderUri?.let { uri ->
        runCatching {
            val documentId = DocumentsContract.getTreeDocumentId(uri)
            documentId.substringAfter(':').ifBlank { documentId }
        }.getOrDefault("")
    }
    val selectedLocationLabel = if (selectedFolderPath.isNullOrBlank()) {
        defaultLocation
    } else {
        stringResource(R.string.settings_selected_folder_label, selectedFolderPath)
    }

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

    fun openMedia(uri: Uri, mimeType: String) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(viewIntent, context.getString(R.string.action_open_file)))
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
                            val published = mediaStorePublisher.publish(file, contentType, selectedFolderUri)
                            historyStore.add(
                                DownloadedMediaItem(
                                    uri = published.uri,
                                    displayName = published.displayName,
                                    mimeType = published.mimeType,
                                    locationLabel = published.locationLabel
                                )
                            )
                            mainHandler.post {
                                publicMediaUri = published.uri
                                publicMediaMimeType = published.mimeType
                                downloadHistory = historyStore.load()
                                downloadStatus = "complete"
                            }
                        } catch (error: Exception) {
                            mainHandler.post {
                                downloadError = if (error.message?.contains("not a supported media file") == true) {
                                    DownloadError.UnsupportedContent(contentType)
                                } else {
                                    DownloadError.Storage()
                                }
                                downloadStatus = "failed"
                            }
                        }
                    }
                }

                override fun onFailure(error: DownloadError) {
                    downloadError = error
                    downloadStatus = if (error is DownloadError.Cancelled) "cancelled"
                    else if (error is DownloadError.UnsupportedContent) "unsupported" else "failed"
                    downloadHandle = null
                }
            }
        )
        destination = AppDestination.DOWNLOADS.name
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
                    history = downloadHistory,
                    onCancel = { downloadHandle?.cancel() },
                    onRetry = { startDownload(downloadUrl) },
                    onOpenLatest = {
                        val uri = publicMediaUri
                        val mime = publicMediaMimeType
                        if (uri != null && mime != null) openMedia(uri, mime)
                    },
                    onOpenMedia = { openMedia(it.uri, it.mimeType) }
                )
                AppDestination.SETTINGS -> SettingsScreen(
                    contentPadding = padding,
                    selectedTheme = theme,
                    onThemeSelected = { themeName = it.name },
                    downloadLocation = selectedLocationLabel,
                    onChooseDownloadFolder = { folderPicker.launch(selectedFolderUri) },
                    onResetDownloadFolder = {
                        selectedFolderUri?.let { uri ->
                            runCatching {
                                context.contentResolver.releasePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                )
                            }
                        }
                        selectedFolderUri = null
                        preferences.edit().remove(KEY_DOWNLOAD_FOLDER).apply()
                    }
                )
            }
        }
    }
}

private const val KEY_DOWNLOAD_FOLDER = "download_folder_uri"
