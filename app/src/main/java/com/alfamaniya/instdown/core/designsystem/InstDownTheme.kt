package com.alfamaniya.instdown.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4), onPrimary = Color.White,
    primaryContainer = Color(0xFFEADDFF), onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71), secondaryContainer = Color(0xFFE8DEF8),
    background = Color(0xFFF8F7FC), surface = Color(0xFFFFFBFF),
    surfaceVariant = Color(0xFFECE6F0), outline = Color(0xFF79747E)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF), onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B), onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC), secondaryContainer = Color(0xFF4A4458),
    background = Color(0xFF121118), surface = Color(0xFF1B1A22),
    surfaceVariant = Color(0xFF49454F), outline = Color(0xFF938F99)
)

@Composable
fun InstDownTheme(mode: AppThemeMode, systemDarkTheme: Boolean, content: @Composable () -> Unit) {
    val useDarkTheme = when (mode) {
        AppThemeMode.SYSTEM -> systemDarkTheme
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (useDarkTheme) DarkColors else LightColors, content = content)
}
