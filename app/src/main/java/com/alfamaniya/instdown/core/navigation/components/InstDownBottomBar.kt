package com.alfamaniya.instdown.core.navigation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.alfamaniya.instdown.R

@Composable
fun InstDownBottomBar(selectedDestination: String, onDestinationSelected: (String) -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedDestination == "HOME",
            onClick = { onDestinationSelected("HOME") },
            icon = { Icon(Icons.Filled.Home, null) },
            label = { Text(stringResource(R.string.navigation_home)) }
        )
        NavigationBarItem(
            selected = selectedDestination == "DOWNLOADS",
            onClick = { onDestinationSelected("DOWNLOADS") },
            icon = { Icon(Icons.Filled.Download, null) },
            label = { Text(stringResource(R.string.navigation_downloads)) }
        )
        NavigationBarItem(
            selected = selectedDestination == "SETTINGS",
            onClick = { onDestinationSelected("SETTINGS") },
            icon = { Icon(Icons.Filled.Settings, null) },
            label = { Text(stringResource(R.string.navigation_settings)) }
        )
    }
}
