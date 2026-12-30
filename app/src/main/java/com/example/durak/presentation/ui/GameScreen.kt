package com.example.durak.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.durak.presentation.DurakUiState
import com.example.durak.presentation.theme.DurakTheme

@Composable
fun GameScreen(
    state: DurakUiState,
    onLeave: () -> Unit,
    onSendChat: (String) -> Unit,
    onSelectCard: (String) -> Unit,
    onAttack: () -> Unit,
    onDefend: (String) -> Unit,
    onThrow: () -> Unit,
    onTake: () -> Unit,
    onDone: () -> Unit
) {
    val room = state.room ?: return
    val game = room.game ?: return
    val you = room.you
    val selected = state.selectedCardId
    val isAttacker = game.attackerId == you
    val isDefender = game.defenderId == you

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Комната ${room.roomCode}",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onLeave) { Text("Выйти") }
        }

        room.players
            .filter { it.id != you }
            .forEach { player ->
                val role = when (player.id) {
                    game.attackerId -> "атакует"
                    game.defenderId -> "защищается"
                    else -> null
                }
                Column {
                    PlayerRow(player = player, youId = you, role = role)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(player.handCount.coerceAtMost(8)) {
                            PlayingCard(faceDown = true, small = true)
                        }
                    }
                }
            }

//        Text(
//            text = "Колода: ${game.deckCount} · " +
//                "Козырь: ${game.trumpSuit ?: "—"} · " +
//                "Лимит: ${game.table.size}/${game.attackLimit}",
//            style = MaterialTheme.typography.bodySmall
//        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Колода: ${game.deckCount} · " +
                        "Лимит: ${game.table.size}/${game.attackLimit} · Козырь:",
                style = MaterialTheme.typography.bodySmall
            )
            TrumpSuit(game.trumpSuit)
        }

        Text(
            text = game.message,
            style = MaterialTheme.typography.titleMedium
        )

        if (game.table.isEmpty()) {
            Text("Стол пуст")
        }

        game.table.forEach { pair ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PlayingCard(card = pair.attack, small = true)
                if (pair.defense != null) {
                    PlayingCard(card = pair.defense, small = true)
                } else {
                    Text("—")
                }
                if (isDefender && pair.defense == null && selected != null) {
                    FilledTonalButton(onClick = { onDefend(pair.id) }) {
                        Text("Побить")
                    }
                }
            }
        }

        if (game.phase == "finished") {
            Text(
                text = when {
                    game.draw -> "Ничья"
                    game.durakId == you -> "Вы — дурак"
                    else -> "Вы победили"
                },
                style = MaterialTheme.typography.headlineSmall
            )
        } else {
            if (game.phase == "attack" && isAttacker && selected != null) {
                Button(onClick = onAttack) { Text("Атаковать") }
            }
            if (game.phase == "defense" && isDefender) {
                OutlinedButton(onClick = onTake) { Text("Беру") }
            }
            if (game.phase == "defense" && !isDefender && selected != null) {
                Button(onClick = onThrow) { Text("Подкинуть") }
            }
            if (game.phase == "defense" &&
                !isDefender &&
                game.table.isNotEmpty() &&
                game.table.all { it.defense != null }
            ) {
                OutlinedButton(onClick = onDone) { Text("Бито") }
            }
        }

        Text(
            text = "Ваши карты (${game.hand.size})",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            game.hand.forEach { card ->
                PlayingCard(
                    card = card,
                    selected = card.id == selected,
                    onClick = { onSelectCard(card.id) }
                )
            }
        }

        Text(
            text = "Выберите карту. Для защиты нажмите «Побить» у нужной атаки.",
            style = MaterialTheme.typography.bodySmall
        )

        ChatPanel(messages = state.chat, onSend = onSendChat)
    }
}


@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFF7F7F2)
@Composable
private fun TrumpLight() {
    DurakTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("♥", "♦", "♣", "♠").forEach { TrumpSuit(it) }
        }
    }
}

@Preview(name = "Dark", showBackground = true, backgroundColor = 0xFF1A1C19)
@Composable
private fun TrumpDark() {
    DurakTheme(darkTheme = true) {
        Row(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("♥", "♦", "♣", "♠").forEach { TrumpSuit(it) }
        }
    }
}
