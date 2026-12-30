package com.example.durak.data.mapper

import com.example.durak.data.remote.*
import com.example.durak.domain.model.*

fun JoinedWire.toDomain() = ServerEvent.Joined(
    roomCode = roomCode,
    playerId = playerId,
    token = token
)

fun ChatHistoryWire.toDomain() = ServerEvent.ChatHistory(
    messages = messages.map { it.toDomain() }
)

fun ChatMessageEnvelopeWire.toDomain() =
    ServerEvent.ChatMessageReceived(message.toDomain())

fun ChatMessageWire.toDomain() = ChatMessage(
    id = id,
    playerId = playerId,
    playerName = playerName,
    text = text,
    sentAt = sentAt
)

fun StateEnvelopeWire.toDomain() =
    ServerEvent.StateChanged(state.toDomain())

fun RoomStateWire.toDomain() = RoomState(
    roomCode = roomCode,
    stage = stage,
    capacity = capacity,
    hostId = hostId,
    you = you,
    players = players.map { it.toDomain() },
    game = game?.toDomain()
)

fun PlayerWire.toDomain() = Player(
    id = id,
    name = name,
    handCount = handCount,
    online = online,
    isHost = isHost
)

fun GameWire.toDomain() = GameState(
    phase = phase,
    deckCount = deckCount,
    trumpCard = trumpCard?.toDomain(),
    trumpSuit = trumpSuit,
    table = table.map { it.toDomain() },
    attackerId = attackerId,
    defenderId = defenderId,
    attackLimit = attackLimit,
    message = message,
    durakId = durakId,
    winnerIds = winnerIds,
    draw = draw,
    hand = hand.map { it.toDomain() }
)

fun CardWire.toDomain() = Card(
    id = id,
    rank = rank,
    value = value,
    suit = suit
)

fun TablePairWire.toDomain() = TablePair(
    id = id,
    attack = attack.toDomain(),
    defense = defense?.toDomain()
)

fun ErrorWire.toDomain() = ServerEvent.Error(message)

fun ClientCommand.toWire(): ClientWire = when (this) {
    is ClientCommand.CreateRoom -> CreateWire(name, capacity)
    is ClientCommand.JoinRoom -> JoinWire(name, code)
    is ClientCommand.Reconnect -> ReconnectWire(code, playerId, token)
    ClientCommand.StartGame -> StartGameWire
    is ClientCommand.Action -> ActionWire(action.toWire())
    is ClientCommand.Chat -> ChatWire(text)
    ClientCommand.Leave -> LeaveWire
    ClientCommand.Keepalive -> KeepaliveWire
}

fun GameAction.toWire(): ActionPayloadWire = when (this) {
    is GameAction.Attack -> AttackWire(cardId)
    is GameAction.Defend -> DefendWire(cardId, attackId)
    is GameAction.ThrowIn -> ThrowInWire(cardId)
    GameAction.Take -> TakeWire
    GameAction.Done -> DoneWire
}
