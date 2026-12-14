package com.example.network

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.fnafSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fnaf_online_settings",
)

data class UserSettings(
    val playerId: String = "",
    val callsign: String = "Guard-01",
    val serverUrl: String = DefaultServerPresets.presets.first().endpointUrl,
    val lastRoomCode: String = "FAZ87",
    val pushToTalkEnabled: Boolean = true,
    val speakerphoneEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val hudScale: Float = 1.0f,
    val highestUnlockedNight: Int = 1,
    val unlockAllNights: Boolean = false,
    val completedNightsBitmask: Int = 0,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0,
    val removeFlashing: Boolean = false,
    val removeStatic: Boolean = false,
    val calmJumpscareAudio: Boolean = false,
    val disableVoiceSfx: Boolean = false,
) {
    fun isNightCompleted(night: Int): Boolean =
        night in 1..7 && ((completedNightsBitmask and (1 shl (night - 1))) != 0)

    fun isNightSelectable(night: Int): Boolean =
        unlockAllNights || night <= highestUnlockedNight
}

class ServerSettingsStore(private val context: Context) {

    private object Keys {
        val PLAYER_ID = stringPreferencesKey("player_id")
        val CALLSIGN = stringPreferencesKey("callsign")
        val SERVER_URL = stringPreferencesKey("server_url")
        val LAST_ROOM_CODE = stringPreferencesKey("last_room_code")
        val PUSH_TO_TALK = booleanPreferencesKey("push_to_talk")
        val SPEAKERPHONE = booleanPreferencesKey("speakerphone")
        val HAPTICS = booleanPreferencesKey("haptics")
        val HUD_SCALE = floatPreferencesKey("hud_scale")
        val HIGHEST_UNLOCKED_NIGHT = intPreferencesKey("highest_unlocked_night")
        val UNLOCK_ALL_NIGHTS = booleanPreferencesKey("unlock_all_nights")
        val COMPLETED_NIGHTS_MASK = intPreferencesKey("completed_nights_mask")
        val MATCHES_PLAYED = intPreferencesKey("matches_played")
        val MATCHES_WON = intPreferencesKey("matches_won")
        val REMOVE_FLASHING = booleanPreferencesKey("remove_flashing")
        val REMOVE_STATIC = booleanPreferencesKey("remove_static")
        val CALM_JUMPSCARE = booleanPreferencesKey("calm_jumpscare")
        val DISABLE_VOICE_SFX = booleanPreferencesKey("disable_voice_sfx")
    }

    val settingsFlow: Flow<UserSettings> = context.fnafSettingsDataStore.data.map { prefs ->
        val storedId = prefs[Keys.PLAYER_ID] ?: UUID.randomUUID().toString().take(8)
        UserSettings(
            playerId = storedId,
            callsign = prefs[Keys.CALLSIGN] ?: "Guard-01",
            serverUrl = prefs[Keys.SERVER_URL] ?: DefaultServerPresets.presets.first().endpointUrl,
            lastRoomCode = prefs[Keys.LAST_ROOM_CODE] ?: "FAZ87",
            pushToTalkEnabled = prefs[Keys.PUSH_TO_TALK] ?: true,
            speakerphoneEnabled = prefs[Keys.SPEAKERPHONE] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            hudScale = prefs[Keys.HUD_SCALE] ?: 1.0f,
            highestUnlockedNight = (prefs[Keys.HIGHEST_UNLOCKED_NIGHT] ?: 1).coerceIn(1, 7),
            unlockAllNights = prefs[Keys.UNLOCK_ALL_NIGHTS] ?: false,
            completedNightsBitmask = prefs[Keys.COMPLETED_NIGHTS_MASK] ?: 0,
            matchesPlayed = prefs[Keys.MATCHES_PLAYED] ?: 0,
            matchesWon = prefs[Keys.MATCHES_WON] ?: 0,
            removeFlashing = prefs[Keys.REMOVE_FLASHING] ?: false,
            removeStatic = prefs[Keys.REMOVE_STATIC] ?: false,
            calmJumpscareAudio = prefs[Keys.CALM_JUMPSCARE] ?: false,
            disableVoiceSfx = prefs[Keys.DISABLE_VOICE_SFX] ?: false,
        )
    }

    suspend fun ensurePlayerId(): String {
        var resolved = ""
        context.fnafSettingsDataStore.edit { prefs ->
            val current = prefs[Keys.PLAYER_ID]
            resolved = if (current.isNullOrBlank()) {
                UUID.randomUUID().toString().take(8).also { prefs[Keys.PLAYER_ID] = it }
            } else {
                current
            }
        }
        return resolved
    }

    suspend fun updateConnectionSettings(
        callsign: String,
        serverUrl: String,
        roomCode: String,
    ) {
        context.fnafSettingsDataStore.edit { prefs ->
            prefs[Keys.CALLSIGN] = callsign.trim().ifEmpty { "Guard-01" }.take(18)
            prefs[Keys.SERVER_URL] = serverUrl.trim()
            prefs[Keys.LAST_ROOM_CODE] = roomCode.trim().uppercase().take(8)
        }
    }

    suspend fun updateAudioAndControlPrefs(
        pushToTalk: Boolean,
        speakerphone: Boolean,
        haptics: Boolean,
        hudScale: Float,
    ) {
        context.fnafSettingsDataStore.edit { prefs ->
            prefs[Keys.PUSH_TO_TALK] = pushToTalk
            prefs[Keys.SPEAKERPHONE] = speakerphone
            prefs[Keys.HAPTICS] = haptics
            prefs[Keys.HUD_SCALE] = hudScale.coerceIn(0.8f, 1.3f)
        }
    }

    suspend fun updateAccessibilityAndProgressionPrefs(
        removeFlashing: Boolean,
        removeStatic: Boolean,
        calmJumpscareAudio: Boolean,
        disableVoiceSfx: Boolean,
        unlockAllNights: Boolean,
    ) {
        context.fnafSettingsDataStore.edit { prefs ->
            prefs[Keys.REMOVE_FLASHING] = removeFlashing
            prefs[Keys.REMOVE_STATIC] = removeStatic
            prefs[Keys.CALM_JUMPSCARE] = calmJumpscareAudio
            prefs[Keys.DISABLE_VOICE_SFX] = disableVoiceSfx
            prefs[Keys.UNLOCK_ALL_NIGHTS] = unlockAllNights
        }
    }

    suspend fun recordNightResult(nightNumber: Int, victory: Boolean) {
        val safeNight = nightNumber.coerceIn(1, 7)
        context.fnafSettingsDataStore.edit { prefs ->
            prefs[Keys.MATCHES_PLAYED] = (prefs[Keys.MATCHES_PLAYED] ?: 0) + 1
            if (victory) {
                prefs[Keys.MATCHES_WON] = (prefs[Keys.MATCHES_WON] ?: 0) + 1
                val prevMask = prefs[Keys.COMPLETED_NIGHTS_MASK] ?: 0
                prefs[Keys.COMPLETED_NIGHTS_MASK] = prevMask or (1 shl (safeNight - 1))
                val prevHighest = (prefs[Keys.HIGHEST_UNLOCKED_NIGHT] ?: 1).coerceIn(1, 7)
                if (safeNight >= prevHighest && safeNight < 7) {
                    prefs[Keys.HIGHEST_UNLOCKED_NIGHT] = (safeNight + 1).coerceAtMost(7)
                }
            }
        }
    }
}
