package com.alfamaniya.instdown.core.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.alfamaniya.instdown.core.designsystem.AppThemeMode
import com.alfamaniya.instdown.core.designsystem.InstDownTheme
import com.alfamaniya.instdown.core.navigation.components.InstDownBottomBar
import com.alfamaniya.instdown.feature.downloads.DownloadsScreen
import com.alfamaniya.instdown.feature.home.HomeScreen
import com.alfamaniya.instdown.feature.settings.SettingsScreen

private enum class AppDestination { HOME, DOWNLOADS, SETTINGS }

@Composable
fun InstDownApp() {
    var destination by rememberSaveable { mutableStateOf(AppDestination.HOME.name) }
    var themeName by rememberSaveable { mutableStateOf(AppThemeMode.SYSTEM.name) }
    val theme = AppThemeMode.valueOf(themeName)

    InstDownTheme(theme, isSystemInDarkTheme()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                InstDownBottomBar(destination) { destination = it }
            }
        ) { padding ->
            when (AppDestination.valueOf(destination)) {
                AppDestination.HOME -> HomeScreen(padding)
                AppDestination.DOWNLOADS -> DownloadsScreen(padding)
                AppDestination.SETTINGS -> SettingsScreen(padding, theme) { themeName = it.name }
            }
        }
    }
}
