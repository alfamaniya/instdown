package com.alfamaniya.instdown.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alfamaniya.instdown.R
import com.alfamaniya.instdown.feature.home.components.HomeHeader
import com.alfamaniya.instdown.feature.home.components.LinkEntryCard
import com.alfamaniya.instdown.feature.home.components.PermissionNotice

@Composable
fun HomeScreen(contentPadding: PaddingValues) {
    var showPrototypeNotice by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp).padding(top = 22.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        HomeHeader()
        LinkEntryCard { showPrototypeNotice = true }
        PermissionNotice()
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(stringResource(R.string.home_how_title), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(14.dp))
                FeatureHint(Icons.Filled.Star, R.string.home_step_one_title, R.string.home_step_one_body)
                Spacer(Modifier.height(14.dp))
                FeatureHint(Icons.Filled.Download, R.string.home_step_two_title, R.string.home_step_two_body)
                Spacer(Modifier.height(14.dp))
                FeatureHint(Icons.Filled.CheckCircle, R.string.home_step_three_title, R.string.home_step_three_body)
            }
        }
    }
    if (showPrototypeNotice) {
        AlertDialog(
            onDismissRequest = { showPrototypeNotice = false },
            title = { Text(stringResource(R.string.prototype_dialog_title)) },
            text = { Text(stringResource(R.string.prototype_dialog_body)) },
            confirmButton = {
                TextButton(onClick = { showPrototypeNotice = false }) {
                    Text(stringResource(R.string.action_got_it))
                }
            }
        )
    }
}

@Composable
private fun FeatureHint(icon: androidx.compose.ui.graphics.vector.ImageVector, title: Int, body: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.secondaryContainer) {
            Box(Modifier.padding(10.dp)) { Icon(icon, null) }
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(body), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
