package com.example.durak.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.durak.R
import com.example.durak.domain.model.GameAction
import com.example.durak.domain.model.ServerEvent
import com.example.durak.domain.usecase.DurakUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DurakViewModel @Inject constructor(
    private val useCases: DurakUseCases,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val savedSession = useCases.loadSession()
    private val savedName = useCases.loadPlayerName()

    private val _uiState = MutableStateFlow(
        DurakUiState(
            serverUrl = savedSession?.serverUrl ?: DEFAULT_SERVER_URL,
            name = savedName.orEmpty(),
            hasSavedSession = savedSession != null
        )
    )
    val uiState: StateFlow<DurakUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            useCases.observeEvents().collect { handleEvent(it) }
        }
    }

    fun onServerUrlChange(value: String) =
        _uiState.update { it.copy(serverUrl = value) }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value) }
        useCases.savePlayerName(value)
    }

    fun onCapacityChange(value: Int) =
        _uiState.update { it.copy(capacity = value) }

    fun onRoomCodeChange(value: String) =
        _uiState.update { it.copy(roomCodeInput = value.uppercase()) }

    fun createRoom() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            return setError(appContext.getString(R.string.error_enter_name))
        }
        useCases.savePlayerName(state.name)
        _uiState.update { it.copy(isConnecting = true, error = null) }
        viewModelScope.launch {
            runCatching {
                useCases.createRoom(
                    serverUrl = state.serverUrl,
                    name = state.name.trim(),
                    capacity = state.capacity
                )
            }.onFailure {
                setError(it.message ?: appContext.getString(R.string.error_connect_failed))
            }
        }
    }

    fun joinRoom() {
        val state = _uiState.value
        val code = state.roomCodeInput.trim().uppercase()
        if (state.name.isBlank() || code.isBlank()) {
            return setError(appContext.getString(R.string.error_enter_name_and_code))
        }
        _uiState.update { it.copy(isConnecting = true, error = null) }
        viewModelScope.launch {
            runCatching {
                useCases.joinRoom(
                    serverUrl = state.serverUrl,
                    name = state.name.trim(),
                    code = code
                )
            }.onFailure {
                setError(it.message ?: appContext.getString(R.string.error_connect_failed))
            }
        }
    }

    fun reconnect() {
        val session = useCases.loadSession()
            ?: return setError(appContext.getString(R.string.error_no_saved_session))
        _uiState.update {
            it.copy(
                isConnecting = true,
                serverUrl = session.serverUrl,
                error = null
            )
        }
        viewModelScope.launch {
            runCatching { useCases.reconnect(session) }
                .onFailure {
                    setError(it.message ?: appContext.getString(R.string.error_reconnect_failed))
                }
        }
    }

    fun startGame() {
        viewModelScope.launch {
            runCatching { useCases.startGame() }
                .onFailure {
                    setError(it.message ?: appContext.getString(R.string.error_start_failed))
                }
        }
    }

    fun leaveRoom() {
        viewModelScope.launch { runCatching { useCases.leave() } }
        useCases.clearSession()
        _uiState.update {
            it.copy(
                screen = Screen.ENTRY,
                room = null,
                chat = emptyList(),
                selectedCardId = null,
                isConnecting = false,
                hasSavedSession = false,
                error = null
            )
        }
    }

    fun sendChat(text: String) {
        val value = text.trim()
        if (value.isEmpty()) return
        viewModelScope.launch {
            runCatching { useCases.chat(value) }
                .onFailure {
                    setError(it.message ?: appContext.getString(R.string.error_chat_send_failed))
                }
        }
    }

    fun selectCard(cardId: String) = _uiState.update {
        it.copy(
            selectedCardId = if (it.selectedCardId == cardId) null else cardId
        )
    }

    fun attackSelected() {
        val cardId = _uiState.value.selectedCardId ?: return
        _uiState.update { it.copy(selectedCardId = null) }
        sendAction(GameAction.Attack(cardId))
    }

    fun defendSelected(attackId: String) {
        val cardId = _uiState.value.selectedCardId ?: return
        _uiState.update { it.copy(selectedCardId = null) }
        sendAction(GameAction.Defend(cardId, attackId))
    }

    fun throwSelected() {
        val cardId = _uiState.value.selectedCardId ?: return
        _uiState.update { it.copy(selectedCardId = null) }
        sendAction(GameAction.ThrowIn(cardId))
    }

    fun takeCards() = sendAction(GameAction.Take)
    fun done() = sendAction(GameAction.Done)

    fun clearError() = _uiState.update { it.copy(error = null) }

    private fun sendAction(action: GameAction) {
        viewModelScope.launch {
            runCatching { useCases.sendAction(action) }
                .onFailure {
                    setError(it.message ?: appContext.getString(R.string.error_action_failed))
                }
        }
    }

    private fun handleEvent(event: ServerEvent) {
        when (event) {
            is ServerEvent.Joined -> _uiState.update {
                it.copy(
                    isConnecting = false,
                    hasSavedSession = true,
                    error = null
                )
            }

            is ServerEvent.StateChanged -> _uiState.update { state ->
                val room = event.state
                val stillSelected = state.selectedCardId?.takeIf { id ->
                    room.game?.hand?.any { it.id == id } == true
                }
                state.copy(
                    room = room,
                    screen = if (room.stage == "game") Screen.GAME else Screen.LOBBY,
                    selectedCardId = stillSelected,
                    isConnecting = false,
                    error = null
                )
            }

            is ServerEvent.ChatHistory -> _uiState.update {
                it.copy(chat = event.messages)
            }

            is ServerEvent.ChatMessageReceived -> _uiState.update { state ->
                if (state.chat.any { it.id == event.message.id }) state
                else state.copy(
                    chat = (state.chat + event.message).takeLast(100)
                )
            }

            is ServerEvent.Error -> setError(event.message)
            ServerEvent.KeepaliveAck -> Unit
        }
    }

    private fun setError(message: String) = _uiState.update {
        it.copy(isConnecting = false, error = message)
    }

    private companion object {
        const val DEFAULT_SERVER_URL = "ws://10.0.2.2:8080"
    }
}
