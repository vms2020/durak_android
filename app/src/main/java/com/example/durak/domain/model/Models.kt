package com.example.durak.domain.model

data class Card(
    val id: String,
    val rank: String,
    val value: Int,
    val suit: String
)

data class TablePair(
    val id: String,
    val attack: Card,
    val defense: Card?
)

data class Player(
    val id: String,
    val name: String,
    val handCount: Int,
    val online: Boolean,
    val isHost: Boolean
)

data class GameState(
    val phase: String,
    val deckCount: Int,
    val trumpCard: Card?,
    val trumpSuit: String?,
    val table: List<TablePair>,
    val attackerId: String?,
    val defenderId: String?,
    val attackLimit: Int,
    val message: String,
    val durakId: String?,
    val winnerIds: List<String>,
    val draw: Boolean,
    val hand: List<Card>
)

data class RoomState(
    val roomCode: String,
    val stage: String,
    val capacity: Int,
    val hostId: String?,
    val you: String,
    val players: List<Player>,
    val game: GameState?
)

data class ChatMessage(
    val id: String,
    val playerId: String,
    val playerName: String,
    val text: String,
    val sentAt: Long
)

data class UserSession(
    val serverUrl: String,
    val roomCode: String,
    val playerId: String,
    val token: String
)

sealed interface ServerEvent {
    data class Joined(
        val roomCode: String,
        val playerId: String,
        val token: String
    ) : ServerEvent

    data class ChatHistory(
        val messages: List<ChatMessage>
    ) : ServerEvent

    data class ChatMessageReceived(
        val message: ChatMessage
    ) : ServerEvent

    data class StateChanged(
        val state: RoomState
    ) : ServerEvent

    data class Error(
        val message: String
    ) : ServerEvent

    data object KeepaliveAck : ServerEvent
}

sealed interface GameAction {
    data class Attack(val cardId: String) : GameAction
    data class Defend(val cardId: String, val attackId: String) : GameAction
    data class ThrowIn(val cardId: String) : GameAction
    data object Take : GameAction
    data object Done : GameAction
}

sealed interface ClientCommand {
    data class CreateRoom(
        val name: String,
        val capacity: Int
    ) : ClientCommand

    data class JoinRoom(
        val name: String,
        val code: String
    ) : ClientCommand

    data class Reconnect(
        val code: String,
        val playerId: String,
        val token: String
    ) : ClientCommand

    data object StartGame : ClientCommand

    data class Action(
        val action: GameAction
    ) : ClientCommand

    data class Chat(
        val text: String
    ) : ClientCommand

    data object Leave : ClientCommand
    data object Keepalive : ClientCommand
}
