package com.example.durak.data.remote

import com.example.durak.data.mapper.toDomain
import com.example.durak.domain.model.ServerEvent
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
//import kotlinx.serialization.json.content
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DurakWebSocketClient @Inject constructor(
    private val client: HttpClient,
    private val json: Json
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var connectionJob: Job? = null
    private var session: DefaultClientWebSocketSession? = null

    private val _events = MutableSharedFlow<ServerEvent>(
        extraBufferCapacity = 128
    )
    val events = _events.asSharedFlow()

    fun connectAndSend(url: String, command: ClientWire) {
        connectionJob?.cancel()
        connectionJob = scope.launch {
            try {
                client.webSocket(urlString = url) {
                    session = this
                    send(
                        Frame.Text(
                            json.encodeToString(ClientWire.serializer(), command)
                        )
                    )
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            decode(frame.readText())?.let {
                                _events.emit(it)
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.emit(
                    ServerEvent.Error(e.message ?: "Ошибка соединения")
                )
            } finally {
                session = null
            }
        }
    }

    suspend fun send(command: ClientWire) {
        val active = session ?: error("Нет соединения с сервером")
        active.send(
            Frame.Text(
                json.encodeToString(ClientWire.serializer(), command)
            )
        )
    }

    private fun decode(text: String): ServerEvent? =
        runCatching {
            val obj = json.parseToJsonElement(text).jsonObject
            when (obj["type"]?.jsonPrimitive?.content) {
                "joined" ->
                    json.decodeFromJsonElement<JoinedWire>(obj).toDomain()
                "chat-history" ->
                    json.decodeFromJsonElement<ChatHistoryWire>(obj).toDomain()
                "chat-message" ->
                    json.decodeFromJsonElement<ChatMessageEnvelopeWire>(obj).toDomain()
                "state" ->
                    json.decodeFromJsonElement<StateEnvelopeWire>(obj).toDomain()
                "error" ->
                    json.decodeFromJsonElement<ErrorWire>(obj).toDomain()
                "keepalive-ack" -> ServerEvent.KeepaliveAck
                else -> null
            }
        }.getOrNull()
}
