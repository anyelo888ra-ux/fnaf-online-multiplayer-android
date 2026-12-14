package com.example.network

import com.squareup.moshi.JsonClass

enum class PlatformType(val label: String) {
    ANDROID("Android"),
    PC_WINDOWS("PC (Win)"),
    PC_LINUX("PC (Linux)"),
}

enum class LobbyLanguage(val code: String, val label: String) {
    ENG("ENG", "English"),
    SPA("SPA", "Español"),
    POR("POR", "Português"),
    RUS("RUS", "Русский"),
    FRA("FRA", "Français"),
    POL("POL", "Polski"),
    DEU("DEU", "Deutsch"),
    JPN("JPN", "日本語"),
    CHN("CHN", "中文"),
}

enum class RoleType(
    val displayName: String,
    val shortCode: String,
    val roomTitle: String,
    val objectiveSummary: String,
) {
    SECURITY_GUARD(
        displayName = "Security Office",
        shortCode = "SEC",
        roomTitle = "Security Office",
        objectiveSummary = "Monitor 11 CCTV cameras (with Night Vision), seal L/R doors, wind Freddy's Music Box, and answer Security Codes.",
    ),
    PARTS_AND_SERVICE(
        displayName = "Parts & Service",
        shortCode = "P&S",
        roomTitle = "Parts & Service",
        objectiveSummary = "Route power between self and reserve, solve terminal ciphers for power, and keep room temp under 120°C.",
    ),
    BACKSTAGE(
        displayName = "Backstage",
        shortCode = "BKS",
        roomTitle = "Backstage",
        objectiveSummary = "Reboot disabled systems (3 stages) and shock Prototype Endo-01 whenever it nears the floor X marker.",
    ),
    JANITOR(
        displayName = "Janitor's Closet",
        shortCode = "JAN",
        roomTitle = "Janitor's Closet",
        objectiveSummary = "Wear the Golden Freddy mask against closet breaches, manage suit oxygen, deploy Audio Lures, and watch Motion Sensors.",
    ),
    PURPLE_GUY(
        displayName = "Purple Guy",
        shortCode = "PG",
        roomTitle = "Shadow Corridor",
        objectiveSummary = "Spend Purple Orbs to jam CCTV feeds, push security code popups, drain door power, and surge animatronics.",
    ),
    SPECTATOR(
        displayName = "Spectate (Sit Out)",
        shortCode = "SPEC",
        roomTitle = "Observation Booth",
        objectiveSummary = "Observe the facility cameras and teammate status without taking hazards, coordinating voice callouts.",
    ),
}

enum class GameMode(val displayName: String, val description: String) {
    STORY_COOP(
        displayName = "Story Mode",
        description = "1–4 Players (+ Spectator) • Survive Nights 1 through 7 together from 12 AM to 6 AM.",
    ),
    PURPLE_GUY_MODE(
        displayName = "Purple Guy",
        description = "1–5 Players • One player controls Purple Guy with configurable Threat Strength against staff.",
    ),
    ENDLESS_SHIFT(
        displayName = "Overtime 20/20",
        description = "High-pressure survival shift featuring Night 6 & Night 7 hazard pacing.",
    ),
}

enum class ConnectionStatus(val label: String) {
    DISCONNECTED("Offline"),
    CONNECTING("Connecting..."),
    CONNECTED("Connected"),
    RECONNECTING("Reconnecting..."),
    ERROR("Connection Error"),
}

data class ServerPreset(
    val id: String,
    val name: String,
    val endpointUrl: String,
    val description: String,
)

object DefaultServerPresets {
    val presets = listOf(
        ServerPreset(
            id = "local_pc_host",
            name = "PC Cross-Play LAN Host",
            endpointUrl = "ws://10.0.2.2:7777/ws",
            description = "Connect to a PC host on local network or Android emulator bridge (10.0.2.2:7777).",
        ),
        ServerPreset(
            id = "custom_relay",
            name = "Community Relay Server",
            endpointUrl = "wss://fnaf-online-relay.example.org/ws",
            description = "Configurable WSS relay endpoint for public & private room codes.",
        ),
    )
}

@JsonClass(generateAdapter = true)
data class PlayerNetworkState(
    val playerId: String,
    val callsign: String,
    val platform: String = PlatformType.ANDROID.name,
    val role: String = RoleType.SECURITY_GUARD.name,
    val isReady: Boolean = false,
    val isHost: Boolean = false,
    val roomLocation: String = "Lobby",
    val posX: Float = 0.5f,
    val posY: Float = 0.5f,
    val facingAngle: Float = 0f,
    val isSpeaking: Boolean = false,
    val flashlightOn: Boolean = false,
    val isAlive: Boolean = true,
    val pingMs: Int = 0,
)

@JsonClass(generateAdapter = true)
data class AnimatronicNetworkState(
    val id: String,
    val name: String,
    val camId: String,
    val threatLevel: Int,
    val distanceToOffice: Float,
    val isStalled: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class RoomLobbySnapshot(
    val roomCode: String,
    val mode: String = GameMode.STORY_COOP.name,
    val nightNumber: Int = 1,
    val hour: Int = 0,
    val powerPercent: Float = 100f,
    val leftDoorClosed: Boolean = false,
    val rightDoorClosed: Boolean = false,
    val leftLightOn: Boolean = false,
    val rightLightOn: Boolean = false,
    val activeAlert: String? = null,
    val isMatchActive: Boolean = false,
    val isPublicLobby: Boolean = true,
    val lobbyLanguage: String = LobbyLanguage.ENG.code,
    val shuffleRoles: Boolean = false,
    val purpleGuyStrength: Int = 4,
    val musicBoxPercent: Float = 100f,
    val partsTempCelsius: Float = 38f,
    val endoProximity: Float = 0.1f,
    val janitorOxygen: Float = 100f,
    val players: List<PlayerNetworkState> = emptyList(),
    val animatronics: List<AnimatronicNetworkState> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class NetworkEnvelope(
    val type: String,
    val roomCode: String = "",
    val playerId: String = "",
    val timestampMs: Long = System.currentTimeMillis(),
    val payloadJson: String = "{}",
)

@JsonClass(generateAdapter = true)
data class JoinRoomPayload(
    val callsign: String,
    val platform: String,
    val roomCode: String,
    val createIfMissing: Boolean,
    val preferredMode: String,
    val isPublicLobby: Boolean = true,
    val lobbyPassword: String = "",
    val language: String = LobbyLanguage.ENG.code,
)

@JsonClass(generateAdapter = true)
data class RoomActionPayload(
    val action: String,
    val targetId: String = "",
    val value: Float = 0f,
    val message: String = "",
)

@JsonClass(generateAdapter = true)
data class VoiceFramePayload(
    val playerId: String,
    val callsign: String,
    val level: Float,
    val pcmBase64: String,
)
