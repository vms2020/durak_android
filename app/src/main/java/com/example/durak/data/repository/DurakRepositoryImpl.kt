package com.example.durak.data.repository

import com.example.durak.data.mapper.toWire
import com.example.durak.data.remote.DurakWebSocketClient
import com.example.durak.data.session.SessionStore
import com.example.durak.data.session.StoredSession
import com.example.durak.data.session.toDomain
import com.example.durak.domain.model.ClientCommand
import com.example.durak.domain.model.ServerEvent
import com.example.durak.domain.model.UserSession
import com.example.durak.domain.repository.DurakRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DurakRepositoryImpl @Inject constructor(
    private val client: DurakWebSocketClient,
    private val sessionStore: SessionStore
) : DurakRepository {

    private var currentServerUrl: String = ""

    override val events: Flow<ServerEvent> =
        client.events.onEach { event ->
            if (event is ServerEvent.Joined) {
                sessionStore.save(
                    StoredSession(
                        serverUrl = currentServerUrl,
                        roomCode = event.roomCode,
                        playerId = event.playerId,
                        token = event.token
                    )
                )
            }
        }

    override suspend fun connectAndSend(
        serverUrl: String,
        command: ClientCommand
    ) {
        currentServerUrl = normalizeServerUrl(serverUrl)
        client.connectAndSend(
            url = currentServerUrl,
            command = command.toWire()
        )
    }

    override suspend fun send(command: ClientCommand) {
        client.send(command.toWire())
    }

    override fun loadSession(): UserSession? =
        sessionStore.load()?.toDomain()

    override fun clearSession() = sessionStore.clear()

    private fun normalizeServerUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        return when {
            trimmed.startsWith("ws://") || trimmed.startsWith("wss://") -> trimmed
            trimmed.startsWith("http://") -> "ws://" + trimmed.removePrefix("http://")
            trimmed.startsWith("https://") -> "wss://" + trimmed.removePrefix("https://")
            else -> "ws://$trimmed"
        }
    }
}
