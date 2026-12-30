package com.example.durak.domain.usecase

import com.example.durak.data.session.SessionStore
import com.example.durak.domain.model.ClientCommand
import com.example.durak.domain.model.GameAction
import com.example.durak.domain.model.ServerEvent
import com.example.durak.domain.model.UserSession
import com.example.durak.domain.repository.DurakRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DurakUseCases @Inject constructor(
    private val repository: DurakRepository,
    private val sessionStore: SessionStore
) {

    fun observeEvents(): Flow<ServerEvent> = repository.events

    fun loadSession(): UserSession? = repository.loadSession()

    fun clearSession() = repository.clearSession()

    suspend fun createRoom(serverUrl: String, name: String, capacity: Int) =
        repository.connectAndSend(
            serverUrl = serverUrl,
            command = ClientCommand.CreateRoom(name, capacity)
        )

    suspend fun joinRoom(serverUrl: String, name: String, code: String) =
        repository.connectAndSend(
            serverUrl = serverUrl,
            command = ClientCommand.JoinRoom(name, code)
        )

    suspend fun reconnect(session: UserSession) =
        repository.connectAndSend(
            serverUrl = session.serverUrl,
            command = ClientCommand.Reconnect(
                code = session.roomCode,
                playerId = session.playerId,
                token = session.token
            )
        )

    suspend fun startGame() =
        repository.send(ClientCommand.StartGame)

    suspend fun sendAction(action: GameAction) =
        repository.send(ClientCommand.Action(action))

    suspend fun chat(text: String) =
        repository.send(ClientCommand.Chat(text))

    suspend fun leave() =
        repository.send(ClientCommand.Leave)

    fun loadPlayerName(): String? = sessionStore.loadPlayerName()

    fun savePlayerName(name: String) = sessionStore.savePlayerName(name)
}
