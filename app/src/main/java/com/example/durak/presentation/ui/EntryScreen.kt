package com.example.durak.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.durak.presentation.DurakUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(
    state: DurakUiState,
    onServerUrlChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onCapacityChange: (Int) -> Unit,
    onRoomCodeChange: (String) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
    onReconnect: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Подкидной дурак",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Android-клиент для durak_web",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = state.serverUrl,
            onValueChange = onServerUrlChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Адрес сервера") },
            singleLine = true
        )

        OutlinedTextField(
            value = state.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ваше имя") },
            singleLine = true
        )

        Text(
            text = "Количество игроков",
            style = MaterialTheme.typography.titleSmall
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (2..6).forEach { value ->
                FilterChip(
                    selected = state.capacity == value,
                    onClick = { onCapacityChange(value) },
                    label = { Text(value.toString()) }
                )
            }
        }

        Button(
            onClick = onCreate,
            enabled = !state.isConnecting,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isConnecting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Создать комнату")
            }
        }

        Text(
            text = "— или —",
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        OutlinedTextField(
            value = state.roomCodeInput,
            onValueChange = onRoomCodeChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Код комнаты") },
            singleLine = true
        )

        OutlinedButton(
            onClick = onJoin,
            enabled = !state.isConnecting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Войти в комнату")
        }

        if (state.hasSavedSession) {
            TextButton(
                onClick = onReconnect,
                enabled = !state.isConnecting,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Вернуться в прошлую комнату")
            }
        }

        Text(
            text = "Эмулятор: ws://10.0.2.2:8080 · устройство: ws://<IP-компьютера>:8080",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
