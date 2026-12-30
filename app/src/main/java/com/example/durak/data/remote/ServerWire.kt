package com.example.durak.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class JoinedWire(
    val roomCode: String,
    val playerId: String,
    val token: String
)

@Serializable
data class ChatHistoryWire(
    val messages: List<ChatMessageWire> = emptyList()
)

@Serializable
data class ChatMessageEnvelopeWire(
    val message: ChatMessageWire
)

@Serializable
data class ChatMessageWire(
    val id: String,
    val playerId: String,
    val playerName: String,
    val text: String,
    val sentAt: Long = 0L
)

@Serializable
data class StateEnvelopeWire(
    val state: RoomStateWire
)

@Serializable
data class RoomStateWire(
    val roomCode: String,
    val stage: String,
    val capacity: Int,
    val hostId: String? = null,
    val you: String,
    val players: List<PlayerWire> = emptyList(),
    val game: GameWire? = null
)

@Serializable
data class PlayerWire(
    val id: String,
    val name: String,
    val handCount: Int = 0,
    val online: Boolean = true,
    val isHost: Boolean = false
)

@Serializable
data class GameWire(
    val phase: String,
    val deckCount: Int = 0,
    val trumpCard: CardWire? = null,
    val trumpSuit: String? = null,
    val table: List<TablePairWire> = emptyList(),
    val attackerId: String? = null,
    val defenderId: String? = null,
    val attackLimit: Int = 6,
    val message: String = "",
    val durakId: String? = null,
    val winnerIds: List<String> = emptyList(),
    val draw: Boolean = false,
    val hand: List<CardWire> = emptyList()
)

@Serializable
data class CardWire(
    val id: String,
    val rank: String,
    val value: Int,
    val suit: String
)

@Serializable
data class TablePairWire(
    val id: String,
    val by: String? = null,
    val attack: CardWire,
    val defense: CardWire? = null,
    val defendedBy: String? = null
)

@Serializable
data class ErrorWire(
    val message: String = ""
)
