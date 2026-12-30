package com.example.durak.presentation.ui


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.durak.R
import com.example.durak.domain.model.ChatMessage
import com.example.durak.domain.model.Player
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.durak.domain.model.Card as GameCard

@Composable
fun PlayingCard(
    card: GameCard? = null,
    faceDown: Boolean = false,
    selected: Boolean = false,
    small: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val width  = if (small) 44.dp else 64.dp
    val height = if (small) 64.dp else 92.dp

    val borderColor = if (selected) MaterialTheme.colorScheme.primary
    else Color(0xFFBDBDBD)
    val clickModifier = if (onClick != null) Modifier.clickable { onClick() } else Modifier

    val model = remember(faceDown, card?.id) {
        when {
            faceDown -> CardAssets.BACK_URI
            card != null -> CardAssets.assetUri(card)
            else -> null
        }
    }

    Surface(
        modifier = Modifier
            .width(width)
            .height(height)
            .then(clickModifier),
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        shadowElevation = 2.dp
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = when {
                    faceDown -> stringResource(R.string.card_back)
                    card != null -> "${card.rank}${card.suit}"
                    else -> null
                },
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Fallback на случай, если модель не сформирована
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("?", color = Color.Gray)
            }
        }
    }
}

@Composable
fun PlayerRow(
    player: Player,
    youId: String,
    role: String? = null
) {
    val youSuffix = stringResource(R.string.player_you_suffix)
    val hostBadge = stringResource(R.string.player_host_badge)
    val offline = stringResource(R.string.player_offline)
    val cardWord = pluralStringResource(
        R.plurals.card,
        player.handCount,
        player.handCount
    )

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    MaterialTheme.colorScheme.primaryContainer,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = player.name.take(1).uppercase())
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildString {
                    append(player.name)
                    if (player.id == youId) append(" ").append(youSuffix)
                    if (player.isHost) append(" ").append(hostBadge)
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = buildString {
                    append(cardWord)
                    if (!player.online) append(" · ").append(offline)
                    if (!role.isNullOrBlank()) append(" · ").append(role)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChatPanel(
    messages: List<ChatMessage>,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf("") }
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.chat_title),
            style = MaterialTheme.typography.titleMedium
        )
        if (messages.isEmpty()) {
            Text(
                text = stringResource(R.string.chat_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        messages.takeLast(8).forEach { message ->
            Column {
                Text(
                    text = "${message.playerName} · ${formatTime(message.sentAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(R.string.chat_input_label)) },
                maxLines = 3
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val value = text.trim()
                    if (value.isNotEmpty()) {
                        onSend(value)
                        text = ""
                    }
                }
            ) { Text(stringResource(R.string.chat_send)) }
        }
    }
}

private fun formatTime(millis: Long): String = runCatching {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))
}.getOrDefault("")

@Composable
fun TrumpSuit(suit: String?) {
    if (suit.isNullOrBlank()) {
        Text(stringResource(R.string.no_suit), style = MaterialTheme.typography.bodySmall)
        return
    }

    val isRed = suit == "♥" || suit == "♦"

    // Красный — фиксированный, читается на любом фоне.
    // Чёрный берём из темы: в dark это светло-серый onBackground, в light — тёмный.
    val color = if (isRed) {
        Color(0xFFE53935)                 // Material Red 600
    } else {
        MaterialTheme.colorScheme.onBackground
    }

    Text(
        text = "$suit\uFE0E",              // ← text presentation, не эмодзи
        color = color,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}
