package com.alfamaniya.instdown.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alfamaniya.instdown.R
import com.alfamaniya.instdown.core.designsystem.AppThemeMode

@Composable
fun SettingsScreen(contentPadding: PaddingValues, selectedTheme: AppThemeMode, onThemeSelected: (AppThemeMode) -> Unit) {
    Column(Modifier.fillMaxSize().padding(contentPadding).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Settings, null)
                    Text(stringResource(R.string.settings_theme_title), Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.titleMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selectedTheme == AppThemeMode.SYSTEM, { onThemeSelected(AppThemeMode.SYSTEM) },
                        label = { Text(stringResource(R.string.theme_system)) },
                        leadingIcon = { Icon(Icons.Filled.Settings, null) })
                    FilterChip(selectedTheme == AppThemeMode.LIGHT, { onThemeSelected(AppThemeMode.LIGHT) },
                        label = { Text(stringResource(R.string.theme_light)) },
                        leadingIcon = { Icon(Icons.Filled.LightMode, null) })
                    FilterChip(selectedTheme == AppThemeMode.DARK, { onThemeSelected(AppThemeMode.DARK) },
                        label = { Text(stringResource(R.string.theme_dark)) },
                        leadingIcon = { Icon(Icons.Filled.DarkMode, null) })
                }
            }
        }
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Language, null)
                    Text(stringResource(R.string.settings_language_title), Modifier.padding(start = 10.dp),
                        style = MaterialTheme.typography.titleMedium)
                }
                Text(stringResource(R.string.settings_language_body), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(stringResource(R.string.settings_version), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
