package com.alfamaniya.instdown.feature.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.alfamaniya.instdown.R

@Composable
fun LinkEntryCard(onContinue: () -> Unit) {
    var link by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(stringResource(R.string.home_hero_title), style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(stringResource(R.string.home_hero_body), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer)
            OutlinedTextField(
                value = link, onValueChange = { link = it }, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.link_placeholder)) },
                leadingIcon = { Icon(Icons.Filled.Link, null) },
                trailingIcon = {
                    TextButton(onClick = { clipboard.getText()?.text?.let { link = it.trim() } }) {
                        Text(stringResource(R.string.action_paste))
                    }
                },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(16.dp)
            )
            Button(onClick = onContinue, enabled = link.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)) {
                Text(stringResource(R.string.action_check_link))
            }
        }
    }
}
