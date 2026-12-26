package com.alfamaniya.instdown.feature.downloads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alfamaniya.instdown.R
import com.alfamaniya.instdown.domain.download.DownloadProgress
import java.io.File

@Composable
fun DownloadsScreen(
    contentPadding: PaddingValues,
    status: String,
    progress: DownloadProgress?,
    file: File?,
    errorMessage: String?,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onOpen: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(contentPadding).padding(horizontal = 28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (status == "idle") {
            Surface(modifier = Modifier.size(116.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(54.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(Modifier.size(24.dp))
            Text(stringResource(R.string.downloads_title), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.size(9.dp))
            Text(stringResource(R.string.downloads_empty_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 12.dp))
            Spacer(Modifier.size(18.dp))
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceVariant) {
                androidx.compose.foundation.layout.Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.size(7.dp))
                    Text(stringResource(R.string.downloads_empty_badge), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            Text(stringResource(R.string.downloads_title), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.size(18.dp))
            Text(
                when (status) {
                    "downloading" -> stringResource(R.string.download_status_running)
                    "saving" -> stringResource(R.string.download_status_saving)
                    "complete", "complete_private" -> stringResource(R.string.download_status_complete)
                    "cancelled" -> stringResource(R.string.download_status_cancelled)
                    else -> stringResource(R.string.download_status_failed)
                },
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.size(12.dp))
            if (status == "downloading") {
                if (progress?.percent == null) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    val percent = progress.percent ?: 0
                    LinearProgressIndicator(progress = { percent / 100f }, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    progress?.let { value ->
                        value.percent?.let { percent -> "$percent%" } ?: (value.downloadedBytes / 1024).toString() + " KB"
                    } ?: stringResource(R.string.download_status_preparing),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.size(16.dp))
                OutlinedButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel_download)) }
            }
            if (status == "saving") {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.size(10.dp))
            }
            if ((status == "complete" || status == "complete_private") && file != null) {
                Text(file.name, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.size(6.dp))
                Text(
                    stringResource(
                        if (status == "complete") R.string.download_saved_public
                        else R.string.download_saved_private_fallback
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (status == "complete") {
                    Spacer(Modifier.size(14.dp))
                    OutlinedButton(onClick = onOpen) { Text(stringResource(R.string.action_open_file)) }
                }
            }
            if (status == "failed" || status == "cancelled") {
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.size(10.dp))
                }
                OutlinedButton(onClick = onRetry, enabled = status == "failed") { Text(stringResource(R.string.action_retry_download)) }
            }
        }
    }
}
