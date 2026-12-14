package com.example.game

import com.example.network.AnimatronicNetworkState
import com.example.network.GameMode
import com.example.network.LobbyLanguage
import com.example.network.PlatformType
import com.example.network.PlayerNetworkState
import com.example.network.RoleType

data class SecurityCameraNode(
    val id: String,
    val shortLabel: String,
    val roomName: String,
    val mapX: Float,
    val mapY: Float,
    val audioOnly: Boolean = false,
)

object FacilityCameras {
    val all = listOf(
        SecurityCameraNode("CAM_1A", "1A", "Show Stage", 0.48f, 0.14f),
        SecurityCameraNode("CAM_1B", "1B", "Dining Area", 0.44f, 0.36f),
        SecurityCameraNode("CAM_1C", "1C", "Pirate Cove", 0.22f, 0.42f),
        SecurityCameraNode("CAM_2A", "2A", "West Hall", 0.26f, 0.68f),
        SecurityCameraNode("CAM_2B", "2B", "W. Hall Corner", 0.26f, 0.85f),
        SecurityCameraNode("CAM_3", "3", "Janitor Closet", 0.12f, 0.62f),
        SecurityCameraNode("CAM_4A", "4A", "East Hall", 0.68f, 0.68f),
        SecurityCameraNode("CAM_4B", "4B", "E. Hall Corner", 0.68f, 0.85f),
        SecurityCameraNode("CAM_5", "5", "Backstage", 0.16f, 0.24f),
        SecurityCameraNode("CAM_6", "6", "Kitchen", 0.82f, 0.56f, audioOnly = true),
        SecurityCameraNode("CAM_7", "7", "Parts & Service", 0.82f, 0.26f),
    )
}

data class NightSpec(
    val nightNumber: Int,
    val title: String,
    val badgeLabel: String,
    val aggressionFactor: Float,
    val powerDrainMultiplier: Float,
    val hourDurationSeconds: Int,
    val summary: String,
    val isOvertimeNight: Boolean = false,
)

object FacilityNights {
    val all = listOf(
        NightSpec(
            nightNumber = 1,
            title = "Night 1 • Orientation",
            badgeLabel = "N1",
            aggressionFactor = 0.24f,
            powerDrainMultiplier = 1.00f,
            hourDurationSeconds = 26,
            summary = "Introductory shift. Bonnie and Chica patrol dining and hallways while team comms sync.",
        ),
        NightSpec(
            nightNumber = 2,
            title = "Night 2 • Pirate Watch",
            badgeLabel = "N2",
            aggressionFactor = 0.33f,
            powerDrainMultiplier = 1.12f,
            hourDurationSeconds = 26,
            summary = "Foxy sprints from Pirate Cove; keep Freddy's Music Box wound and doors timed.",
        ),
        NightSpec(
            nightNumber = 3,
            title = "Night 3 • Midweek Surge",
            badgeLabel = "N3",
            aggressionFactor = 0.42f,
            powerDrainMultiplier = 1.24f,
            hourDurationSeconds = 27,
            summary = "Freddy joins active routes; Prototype Endo-01 stirs in Backstage.",
        ),
        NightSpec(
            nightNumber = 4,
            title = "Night 4 • Thermal Strain",
            badgeLabel = "N4",
            aggressionFactor = 0.51f,
            powerDrainMultiplier = 1.36f,
            hourDurationSeconds = 28,
            summary = "Security Code popups and Parts & Service heat spikes demand fast coordination.",
        ),
        NightSpec(
            nightNumber = 5,
            title = "Night 5 • Final Hours",
            badgeLabel = "N5",
            aggressionFactor = 0.60f,
            powerDrainMultiplier = 1.48f,
            hourDurationSeconds = 28,
            summary = "High-aggression multi-corridor assaults; every watt in reserve matters.",
        ),
        NightSpec(
            nightNumber = 6,
            title = "NIGHT SIX!?",
            badgeLabel = "N6!?",
            aggressionFactor = 0.72f,
            powerDrainMultiplier = 1.62f,
            hourDurationSeconds = 30,
            summary = "Unscheduled overtime shift. Rapid Freddy/Foxy rushes and frequent system faults.",
            isOvertimeNight = true,
        ),
        NightSpec(
            nightNumber = 7,
            title = "Night 7 • 20/20 Nightmare",
            badgeLabel = "N7",
            aggressionFactor = 0.85f,
            powerDrainMultiplier = 1.78f,
            hourDurationSeconds = 32,
            summary = "Maximum difficulty. Relentless animatronic AI, Endo-01 shocks, and tight oxygen reserves.",
            isOvertimeNight = true,
        ),
    )

    fun specFor(night: Int): NightSpec =
        all.firstOrNull { it.nightNumber == night.coerceIn(1, 7) } ?: all.first()
}

data class RoleTask(
    val id: String,
    val title: String,
    val progress: Float = 0f,
    val isCompleted: Boolean = false,
)

data class CommsLogEntry(
    val id: Long,
    val sender: String,
    val text: String,
    val isAlert: Boolean = false,
)

enum class MatchOutcome {
    ONGOING,
    VICTORY_6AM,
    POWER_OUTAGE_DEFEAT,
    JUMPSCARE_DEFEAT,
}

data class GameSessionState(
    val roomCode: String = "FAZ87",
    val isOfflinePractice: Boolean = false,
    val isPublicLobby: Boolean = true,
    val lobbyPassword: String = "",
    val lobbyLanguage: LobbyLanguage = LobbyLanguage.ENG,
    val shuffleRoles: Boolean = false,
    val purpleGuyStrength: Int = 4,
    val mode: GameMode = GameMode.STORY_COOP,
    val nightNumber: Int = 1,
    val hour: Int = 0, // 0 = 12 AM .. 6 = 6 AM
    val nightElapsedSeconds: Int = 0,
    val powerPercent: Float = 100f,
    val reservePowerPercent: Float = 45f,
    val generatorChargeCooldownSec: Int = 0,
    val leftDoorClosed: Boolean = false,
    val rightDoorClosed: Boolean = false,
    val leftLightOn: Boolean = false,
    val rightLightOn: Boolean = false,
    val cameraTabletOpen: Boolean = false,
    val nightVisionActive: Boolean = false,
    val selectedCamId: String = "CAM_1A",
    val cameraJammedUntilMs: Long = 0L,
    // Authentic role-specific mechanics
    val musicBoxPercent: Float = 100f,
    val activeSecurityCode: String? = null,
    val securityCodeSecondsLeft: Int = 0,
    val partsTempCelsius: Float = 38f,
    val partsOverheated: Boolean = false,
    val endoProximity: Float = 0.12f,
    val endoShockCost: Float = 3f,
    val systemsOfflineCount: Int = 0,
    val janitorOxygen: Float = 100f,
    val janitorMaskClosed: Boolean = false,
    val janitorExposure: Float = 0f,
    val janitorMotionSensorOn: Boolean = true,
    val audioLureEfficiency: Int = 100,
    val purpleOrbs: Int = 3,
    val cipherTargetWord: String = "FAZBR",
    val localPlayer: PlayerNetworkState = PlayerNetworkState(
        playerId = "local",
        callsign = "Guard-01",
        platform = PlatformType.ANDROID.name,
        role = RoleType.SECURITY_GUARD.name,
        isHost = true,
        isReady = true,
    ),
    val teammates: List<PlayerNetworkState> = emptyList(),
    val animatronics: List<AnimatronicNetworkState> = defaultAnimatronics(),
    val roleTasks: List<RoleTask> = tasksForRole(RoleType.SECURITY_GUARD),
    val lobbyChat: List<CommsLogEntry> = emptyList(),
    val commsFeed: List<CommsLogEntry> = emptyList(),
    val activeThreatAlert: String? = null,
    val jumpscareAnimatronic: String? = null,
    val outcome: MatchOutcome = MatchOutcome.ONGOING,
) {
    val usageLevelBars: Int
        get() {
            var bars = 1
            if (leftDoorClosed) bars++
            if (rightDoorClosed) bars++
            if (leftLightOn || rightLightOn) bars++
            if (cameraTabletOpen) bars++
            if (localPlayer.flashlightOn) bars++
            if (nightVisionActive && cameraTabletOpen) bars++
            return bars.coerceIn(1, 5)
        }

    val formattedClock: String
        get() = if (hour == 0) "12 AM" else "$hour AM"
}

fun defaultAnimatronics(): List<AnimatronicNetworkState> = listOf(
    AnimatronicNetworkState("freddy", "Freddy", "CAM_1A", threatLevel = 1, distanceToOffice = 0.1f),
    AnimatronicNetworkState("bonnie", "Bonnie", "CAM_1B", threatLevel = 2, distanceToOffice = 0.25f),
    AnimatronicNetworkState("chica", "Chica", "CAM_1B", threatLevel = 2, distanceToOffice = 0.25f),
    AnimatronicNetworkState("foxy", "Foxy", "CAM_1C", threatLevel = 1, distanceToOffice = 0.15f),
)

fun tasksForRole(role: RoleType): List<RoleTask> = when (role) {
    RoleType.SECURITY_GUARD -> listOf(
        RoleTask("sec_cam_scan", "Sweep West & East Hall CCTV Feeds"),
        RoleTask("sec_music_box", "Keep Freddy's Music Box Wound"),
        RoleTask("sec_survive", "Clear Security Codes & Survive to 6 AM"),
    )
    RoleType.PARTS_AND_SERVICE -> listOf(
        RoleTask("ps_relay", "Route Reserve Power to Teammates"),
        RoleTask("ps_breaker", "Solve Terminal Cipher for Power"),
        RoleTask("ps_temp", "Keep P&S Rack Temperature < 120°C"),
    )
    RoleType.BACKSTAGE -> listOf(
        RoleTask("bks_gen", "Crank Auxiliary Generator Coils"),
        RoleTask("bks_node", "Reboot Offline Facility Systems"),
        RoleTask("bks_endo", "Shock Prototype Endo-01 at X Zone"),
    )
    RoleType.JANITOR -> listOf(
        RoleTask("jan_oxy", "Replenish Golden Suit Oxygen"),
        RoleTask("jan_mask", "Seal Mask During Closet Exposure"),
        RoleTask("jan_lure", "Deploy Audio Lure & Motion Sensor"),
    )
    RoleType.PURPLE_GUY -> listOf(
        RoleTask("pg_jam", "Spend Orbs to Jam CCTV Feeds"),
        RoleTask("pg_code", "Inject Security Code Popups"),
        RoleTask("pg_surge", "Trigger Animatronic Hallway Surge"),
    )
    RoleType.SPECTATOR -> listOf(
        RoleTask("spec_watch", "Monitor CCTV & Role Status Feeds"),
        RoleTask("spec_comms", "Relay Voice & Quick-Chat Warnings"),
        RoleTask("spec_shift", "Observe Team Until 6 AM"),
    )
}
