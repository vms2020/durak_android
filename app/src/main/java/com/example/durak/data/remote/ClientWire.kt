package com.example.durak.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface ClientWire

@Serializable
@SerialName("create")
data class CreateWire(val name: String, val capacity: Int) : ClientWire

@Serializable
@SerialName("join")
data class JoinWire(val name: String, val code: String) : ClientWire

@Serializable
@SerialName("reconnect")
data class ReconnectWire(
    val code: String,
    val playerId: String,
    val token: String
) : ClientWire

@Serializable
@SerialName("start")
data object StartGameWire : ClientWire

@Serializable
@SerialName("action")
data class ActionWire(val action: ActionPayloadWire) : ClientWire

@Serializable
@SerialName("chat")
data class ChatWire(val text: String) : ClientWire

@Serializable
@SerialName("leave")
data object LeaveWire : ClientWire

@Serializable
@SerialName("keepalive")
data object KeepaliveWire : ClientWire

@Serializable
sealed interface ActionPayloadWire

@Serializable
@SerialName("attack")
data class AttackWire(val cardId: String) : ActionPayloadWire

@Serializable
@SerialName("defend")
data class DefendWire(val cardId: String, val attackId: String) : ActionPayloadWire

@Serializable
@SerialName("throw")
data class ThrowInWire(val cardId: String) : ActionPayloadWire

@Serializable
@SerialName("take")
data object TakeWire : ActionPayloadWire

@Serializable
@SerialName("done")
data object DoneWire : ActionPayloadWire
