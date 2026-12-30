package com.example.durak.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.durak.R
import com.example.durak.presentation.DurakUiState

@Composable
fun LobbyScreen(
    state: DurakUiState,
    onStart: () -> Unit,
    onLeave: () -> Unit,
    onSendChat: (String) -> Unit
) {
    val room = state.room ?: return
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.room_label),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = room.roomCode,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            TextButton(onClick = onLeave) { Text(stringResource(R.string.leave)) }
        }

        TextButton(onClick = { clipboard.setText(AnnotatedString(room.roomCode)) }) {
            Text(stringResource(R.string.copy_code))
        }

        Text(
            text = stringResource(R.string.players_count, room.players.size, room.capacity),
            style = MaterialTheme.typography.titleMedium
        )

        room.players.forEach { player ->
            PlayerRow(player = player, youId = room.you)
        }

        if (room.you == room.hostId) {
            Button(
                onClick = onStart,
                enabled = room.players.size >= 2,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.start_game))
            }
        } else {
            Text(stringResource(R.string.waiting_for_host))
        }

        ChatPanel(messages = state.chat, onSend = onSendChat)
    }
}
