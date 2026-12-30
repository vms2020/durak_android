package com.example.durak.presentation

import com.example.durak.domain.model.ChatMessage
import com.example.durak.domain.model.RoomState

enum class Screen {
    ENTRY,
    LOBBY,
    GAME
}

data class DurakUiState(
    val serverUrl: String = "ws://10.0.2.2:8080",
    val name: String = "",
    val capacity: Int = 2,
    val roomCodeInput: String = "",
    val screen: Screen = Screen.ENTRY,
    val room: RoomState? = null,
    val chat: List<ChatMessage> = emptyList(),
    val selectedCardId: String? = null,
    val error: String? = null,
    val isConnecting: Boolean = false,
    val hasSavedSession: Boolean = false
)
