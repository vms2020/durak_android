package com.example.durak.domain.repository

import com.example.durak.domain.model.ClientCommand
import com.example.durak.domain.model.ServerEvent
import com.example.durak.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface DurakRepository {

    val events: Flow<ServerEvent>

    suspend fun connectAndSend(
        serverUrl: String,
        command: ClientCommand
    )

    suspend fun send(command: ClientCommand)

    fun loadSession(): UserSession?
    fun clearSession()
}
