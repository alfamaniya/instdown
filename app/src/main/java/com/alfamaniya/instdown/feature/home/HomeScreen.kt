package com.alfamaniya.instdown.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alfamaniya.instdown.R
import com.alfamaniya.instdown.feature.home.components.HomeHeader
import com.alfamaniya.instdown.feature.home.components.HowItWorksCard
import com.alfamaniya.instdown.feature.home.components.LinkEntryCard
import com.alfamaniya.instdown.feature.home.components.PermissionNotice

@Composable
fun HomeScreen(contentPadding: PaddingValues) {
    var showPrototypeNotice by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(19.dp)
    ) {
        HomeHeader()
        LinkEntryCard { showPrototypeNotice = true }
        PermissionNotice()
        HowItWorksCard()
        Text(
            stringResource(R.string.home_footer_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(Modifier.height(2.dp))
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
