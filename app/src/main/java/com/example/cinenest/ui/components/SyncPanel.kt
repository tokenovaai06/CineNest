package com.example.cinenest.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.cinenest.data.sync.SyncStatus
import com.example.cinenest.viewmodel.SyncUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Shows the background sync: when it last ran, a button to run it now and an on/off switch
@Composable
fun SyncPanel(
    state: SyncUiState,
    onSyncNow: () -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.autoSync) "Auto sync: every 12 h" else "Auto sync: off",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = syncText(state),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            TextButton(
                onClick = onSyncNow,
                enabled = state.status != SyncStatus.RUNNING
            ) {
                Text(text = "Sync now")
            }
            Switch(
                checked = state.autoSync,
                onCheckedChange = onAutoSyncChange,
                modifier = Modifier.semantics { contentDescription = "Auto sync" }
            )
        }
    }
}

private fun syncText(state: SyncUiState): String = when (state.status) {
    SyncStatus.RUNNING -> "Syncing..."
    SyncStatus.WAITING -> "Waiting for internet..."
    SyncStatus.FAILED -> "Sync failed. Try again."
    SyncStatus.IDLE -> if (state.lastSyncTime == 0L) {
        "Not synced yet"
    } else {
        val formatter = SimpleDateFormat("d MMM, HH:mm", Locale.US)
        "Last sync: ${formatter.format(Date(state.lastSyncTime))}"
    }
}
