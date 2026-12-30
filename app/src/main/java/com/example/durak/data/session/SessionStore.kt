package com.example.durak.data.session

import android.content.SharedPreferences
import com.example.durak.domain.model.UserSession
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Serializable
data class StoredSession(
    val serverUrl: String,
    val roomCode: String,
    val playerId: String,
    val token: String
)

fun StoredSession.toDomain() = UserSession(
    serverUrl = serverUrl,
    roomCode = roomCode,
    playerId = playerId,
    token = token
)

@Singleton
class SessionStore @Inject constructor(
    private val preferences: SharedPreferences,
    private val json: Json
) {

    fun save(session: StoredSession) {
        preferences.edit {
            putString(
                KEY_SESSION,
                json.encodeToString(StoredSession.serializer(), session)
            )
        }
    }

    fun load(): StoredSession? {
        val raw = preferences.getString(KEY_SESSION, null) ?: return null
        return runCatching {
            json.decodeFromString(StoredSession.serializer(), raw)
        }.getOrNull()
    }

    fun clear() {
        preferences.edit { remove(KEY_SESSION) }
    }

    fun savePlayerName(name: String) {
        preferences.edit {
            putString(KEY_PLAYER_NAME, name.trim())
        }
    }

    fun loadPlayerName(): String? =
        preferences.getString(KEY_PLAYER_NAME, null)?.takeIf { it.isNotBlank() }

    private companion object {
        const val KEY_SESSION = "session"
        const val KEY_PLAYER_NAME = "player_name"
    }
}
