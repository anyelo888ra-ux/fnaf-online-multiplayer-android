package com.example.game

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HorrorSoundEngine
import com.example.audio.VoiceCommsController
import com.example.audio.VoiceCommsState
import com.example.network.ConnectionStatus
import com.example.network.CrossPlaySocketClient
import com.example.network.GameMode
import com.example.network.LobbyLanguage
import com.example.network.RoleType
import com.example.network.RoomActionPayload
import com.example.network.ServerEvent
import com.example.network.ServerSettingsStore
import com.example.network.UserSettings
import com.example.network.VoiceFramePayload
import com.example.permissions.MicPermissionState
import com.example.permissions.PermissionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    TITLE,
    LOBBY,
    GAMEPLAY,
    SETTINGS,
    CREDITS,
}

class FnafOnlineViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = ServerSettingsStore(application)
    private val socketClient = CrossPlaySocketClient()
    private val voiceController = VoiceCommsController(application)
    private val soundEngine = HorrorSoundEngine(application)

    private val _currentScreen = MutableStateFlow(AppScreen.TITLE)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _gameState = MutableStateFlow(GameSessionState())
    val gameState: StateFlow<GameSessionState> = _gameState.asStateFlow()

    val connectionStatus: StateFlow<ConnectionStatus> = socketClient.connectionStatus
    val connectionError: StateFlow<String?> = socketClient.lastError
    val latencyMs: StateFlow<Int> = socketClient.latencyMs
    val voiceState: StateFlow<VoiceCommsState> = voiceController.state

    private val _micPermissionState = MutableStateFlow(
        if (PermissionManager.hasMicrophonePermission(application)) {
            MicPermissionState.GRANTED
        } else {
            MicPermissionState.NOT_REQUESTED
        },
    )
    val micPermissionState: StateFlow<MicPermissionState> = _micPermissionState.asStateFlow()

    private val _showMicRationaleDialog = MutableStateFlow(false)
    val showMicRationaleDialog: StateFlow<Boolean> = _showMicRationaleDialog.asStateFlow()

    private val _showSafetyNotice = MutableStateFlow(true)
    val showSafetyNotice: StateFlow<Boolean> = _showSafetyNotice.asStateFlow()

    private var hasPromptedMicBefore = false
    private var simulationJob: Job? = null
    private var lastStateSyncMs = 0L

    private val cipherBank = listOf("FAZBR", "CHICA", "BONNI", "FOXY7", "ENDO1", "STAGE", "POWER", "NIGHT")

    init {
        viewModelScope.launch {
            val id = settingsStore.ensurePlayerId()
            _gameState.update { state ->
                state.copy(localPlayer = state.localPlayer.copy(playerId = id))
            }
            settingsStore.settingsFlow.collect { loaded ->
                _settings.value = loaded
                soundEngine.hapticsEnabled = loaded.hapticsEnabled
                soundEngine.calmJumpscareAudio = loaded.calmJumpscareAudio
                soundEngine.disableVoiceSfx = loaded.disableVoiceSfx
                voiceController.setSpeakerphone(loaded.speakerphoneEnabled)
                _gameState.update { state ->
                    state.copy(
                        roomCode = if (state.roomCode.isBlank()) loaded.lastRoomCode else state.roomCode,
                        localPlayer = state.localPlayer.copy(
                            playerId = loaded.playerId,
                            callsign = loaded.callsign,
                        ),
                    )
                }
            }
        }

        viewModelScope.launch {
            socketClient.events.collect { event ->
                handleServerEvent(event)
            }
        }
    }

    fun dismissSafetyNotice() {
        _showSafetyNotice.value = false
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun refreshMicPermission(activity: Activity?) {
        _micPermissionState.value =
            PermissionManager.resolveMicPermissionState(activity, hasPromptedMicBefore)
    }

    fun markMicPrompted(activity: Activity?, granted: Boolean) {
        hasPromptedMicBefore = true
        _showMicRationaleDialog.value = false
        _micPermissionState.value = if (granted) {
            MicPermissionState.GRANTED
        } else {
            PermissionManager.resolveMicPermissionState(activity, hasPromptedBefore = true)
        }
    }

    fun openMicRationaleDialog() {
        _showMicRationaleDialog.value = true
    }

    fun dismissMicRationaleDialog() {
        _showMicRationaleDialog.value = false
    }

    fun updateConnectionPreferences(callsign: String, serverUrl: String, roomCode: String) {
        viewModelScope.launch {
            settingsStore.updateConnectionSettings(callsign, serverUrl, roomCode)
            _gameState.update { state ->
                state.copy(
                    roomCode = roomCode.trim().uppercase().ifBlank { "FAZ87" },
                    localPlayer = state.localPlayer.copy(callsign = callsign.trim().ifBlank { "Guard-01" }),
                )
            }
        }
    }

    fun updateAudioAndControlPreferences(
        pushToTalk: Boolean,
        speakerphone: Boolean,
        haptics: Boolean,
        hudScale: Float,
    ) {
        viewModelScope.launch {
            settingsStore.updateAudioAndControlPrefs(pushToTalk, speakerphone, haptics, hudScale)
            if (pushToTalk && voiceState.value.isCapturing) {
                stopVoiceTransmit()
            }
        }
    }

    fun updateAccessibilityAndProgression(
        removeFlashing: Boolean,
        removeStatic: Boolean,
        calmJumpscareAudio: Boolean,
        disableVoiceSfx: Boolean,
        unlockAllNights: Boolean,
    ) {
        viewModelScope.launch {
            settingsStore.updateAccessibilityAndProgressionPrefs(
                removeFlashing = removeFlashing,
                removeStatic = removeStatic,
                calmJumpscareAudio = calmJumpscareAudio,
                disableVoiceSfx = disableVoiceSfx,
                unlockAllNights = unlockAllNights,
            )
        }
    }

    fun setLobbyVisibility(isPublic: Boolean, password: String) {
        _gameState.update {
            it.copy(
                isPublicLobby = isPublic,
                lobbyPassword = password.take(16),
            )
        }
    }

    fun selectLobbyLanguage(language: LobbyLanguage) {
        _gameState.update { it.copy(lobbyLanguage = language) }
        sendActionIfOnline("SET_LANGUAGE", message = language.code)
    }

    fun toggleShuffleRoles() {
        _gameState.update { it.copy(shuffleRoles = !it.shuffleRoles) }
        sendActionIfOnline("TOGGLE_SHUFFLE")
    }

    fun setPurpleGuyStrength(strength: Int) {
        val clamped = strength.coerceIn(1, 7)
        _gameState.update { it.copy(purpleGuyStrength = clamped) }
        sendActionIfOnline("SET_PG_STRENGTH", targetId = clamped.toString())
    }

    fun sendLobbyChat(message: String) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        val sender = _gameState.value.localPlayer.callsign
        _gameState.update { state ->
            val updated = (state.lobbyChat + CommsLogEntry(System.currentTimeMillis(), sender, clean)).takeLast(20)
            state.copy(lobbyChat = updated)
        }
        sendActionIfOnline("LOBBY_CHAT", message = clean)
    }

    fun connectCrossPlayLobby(createRoom: Boolean) {
        val currentSettings = _settings.value
        val state = _gameState.value
        val code = state.roomCode.ifBlank { currentSettings.lastRoomCode }.uppercase()
        _gameState.update {
            it.copy(
                isOfflinePractice = false,
                roomCode = code,
                localPlayer = it.localPlayer.copy(isHost = createRoom),
            )
        }
        socketClient.connect(
            endpointUrl = currentSettings.serverUrl,
            roomCode = code,
            playerId = currentSettings.playerId,
            callsign = currentSettings.callsign,
            createIfMissing = createRoom,
            preferredMode = state.mode,
            isPublicLobby = state.isPublicLobby,
            lobbyPassword = state.lobbyPassword,
            language = state.lobbyLanguage,
        )
        appendCommsLog("SYSTEM", "Dialing cross-play server ${currentSettings.serverUrl} [$code]...")
    }

    fun disconnectServer() {
        socketClient.disconnect()
        stopVoiceTransmit()
        simulationJob?.cancel()
        _gameState.update { it.copy(teammates = emptyList(), activeThreatAlert = null) }
    }

    fun selectRole(role: RoleType) {
        _gameState.update { state ->
            val updatedPlayer = state.localPlayer.copy(
                role = role.name,
                roomLocation = role.roomTitle,
            )
            state.copy(
                localPlayer = updatedPlayer,
                roleTasks = tasksForRole(role),
            )
        }
        if (!_gameState.value.isOfflinePractice) {
            socketClient.sendPlayerState(_gameState.value.localPlayer)
        }
    }

    fun selectGameMode(mode: GameMode) {
        _gameState.update { it.copy(mode = mode) }
    }

    fun selectNight(night: Int) {
        val clamped = night.coerceIn(1, 7)
        if (_settings.value.isNightSelectable(clamped)) {
            _gameState.update { it.copy(nightNumber = clamped) }
        }
    }

    fun toggleReady() {
        _gameState.update { state ->
            val updated = state.localPlayer.copy(isReady = !state.localPlayer.isReady)
            state.copy(localPlayer = updated)
        }
        if (!_gameState.value.isOfflinePractice) {
            socketClient.sendPlayerState(_gameState.value.localPlayer)
        }
    }

    fun startMultiplayerMatch() {
        val current = _gameState.value
        if (current.isOfflinePractice) {
            startOfflineSoloShift()
            return
        }
        val chosenRole = if (current.shuffleRoles) {
            RoleType.entries.filter { it != RoleType.SPECTATOR && (current.mode == GameMode.PURPLE_GUY_MODE || it != RoleType.PURPLE_GUY) }.random()
        } else {
            RoleType.entries.firstOrNull { it.name == current.localPlayer.role } ?: RoleType.SECURITY_GUARD
        }
        socketClient.sendRoomAction(
            RoomActionPayload(
                action = "START_MATCH",
                value = current.nightNumber.toFloat(),
                message = current.mode.name,
            ),
        )
        _gameState.update {
            resetShiftFields(it, chosenRole, isOffline = false, roomCode = it.roomCode)
        }
        _currentScreen.value = AppScreen.GAMEPLAY
    }

    fun startOfflineSoloShift() {
        socketClient.disconnect()
        val state = _gameState.value
        val role = if (state.shuffleRoles) {
            RoleType.entries.filter { it != RoleType.SPECTATOR }.random()
        } else {
            RoleType.entries.firstOrNull { it.name == state.localPlayer.role } ?: RoleType.SECURITY_GUARD
        }
        _gameState.value = resetShiftFields(state, role, isOffline = true, roomCode = "SOLO")
        _currentScreen.value = AppScreen.GAMEPLAY
        startOfflineSimulationLoop()
    }

    private fun resetShiftFields(
        state: GameSessionState,
        role: RoleType,
        isOffline: Boolean,
        roomCode: String,
    ): GameSessionState {
        val nightSpec = FacilityNights.specFor(state.nightNumber)
        return state.copy(
            roomCode = roomCode,
            isOfflinePractice = isOffline,
            hour = 0,
            nightElapsedSeconds = 0,
            powerPercent = 100f,
            reservePowerPercent = 45f,
            leftDoorClosed = false,
            rightDoorClosed = false,
            leftLightOn = false,
            rightLightOn = false,
            cameraTabletOpen = false,
            nightVisionActive = false,
            selectedCamId = "CAM_1A",
            cameraJammedUntilMs = 0L,
            musicBoxPercent = 100f,
            activeSecurityCode = null,
            securityCodeSecondsLeft = 0,
            partsTempCelsius = 36f,
            partsOverheated = false,
            endoProximity = 0.1f,
            endoShockCost = 3f,
            systemsOfflineCount = 0,
            janitorOxygen = 100f,
            janitorMaskClosed = false,
            janitorExposure = 0f,
            janitorMotionSensorOn = true,
            audioLureEfficiency = 100,
            purpleOrbs = 3,
            cipherTargetWord = cipherBank.random(),
            localPlayer = state.localPlayer.copy(
                role = role.name,
                roomLocation = role.roomTitle,
                posX = 0.5f,
                posY = 0.5f,
                isAlive = true,
            ),
            teammates = if (isOffline) emptyList() else state.teammates,
            animatronics = defaultAnimatronics(),
            roleTasks = tasksForRole(role),
            commsFeed = listOf(
                CommsLogEntry(
                    id = System.currentTimeMillis(),
                    sender = "SHIFT BRIEF",
                    text = "${nightSpec.title} • ${role.displayName}. ${nightSpec.summary}",
                ),
            ),
            activeThreatAlert = null,
            jumpscareAnimatronic = null,
            outcome = MatchOutcome.ONGOING,
        )
    }

    fun exitGameplayToLobby() {
        simulationJob?.cancel()
        stopVoiceTransmit()
        _gameState.update { it.copy(cameraTabletOpen = false, outcome = MatchOutcome.ONGOING) }
        _currentScreen.value = AppScreen.LOBBY
    }

    fun updateJoystickVector(dx: Float, dy: Float) {
        _gameState.update { state ->
            val newX = (state.localPlayer.posX + dx * 0.045f).coerceIn(0.08f, 0.92f)
            val newY = (state.localPlayer.posY + dy * 0.045f).coerceIn(0.12f, 0.88f)
            val updated = state.localPlayer.copy(posX = newX, posY = newY)
            state.copy(localPlayer = updated)
        }
        val now = System.currentTimeMillis()
        if (!_gameState.value.isOfflinePractice && now - lastStateSyncMs > 75L) {
            lastStateSyncMs = now
            socketClient.sendPlayerState(_gameState.value.localPlayer)
        }
    }

    fun toggleFlashlight() {
        soundEngine.triggerHaptic(20L, 90)
        _gameState.update { state ->
            val next = !state.localPlayer.flashlightOn
            // Flashing Foxy in CAM_1C or West Hall delays him
            val updatedAnims = if (next) {
                state.animatronics.map { anim ->
                    if (anim.id == "foxy" && anim.distanceToOffice >= 0.45f) {
                        anim.copy(isStalled = true, distanceToOffice = (anim.distanceToOffice - 0.15f).coerceAtLeast(0.15f))
                    } else {
                        anim
                    }
                }
            } else {
                state.animatronics
            }
            state.copy(
                localPlayer = state.localPlayer.copy(flashlightOn = next),
                animatronics = updatedAnims,
            )
        }
        if (!_gameState.value.isOfflinePractice) {
            socketClient.sendPlayerState(_gameState.value.localPlayer)
        }
    }

    fun toggleLeftDoor() {
        soundEngine.playDoorSlam()
        _gameState.update { state ->
            if (state.powerPercent <= 0f) return@update state
            state.copy(leftDoorClosed = !state.leftDoorClosed)
        }
        sendActionIfOnline("TOGGLE_LEFT_DOOR")
    }

    fun toggleRightDoor() {
        soundEngine.playDoorSlam()
        _gameState.update { state ->
            if (state.powerPercent <= 0f) return@update state
            state.copy(rightDoorClosed = !state.rightDoorClosed)
        }
        sendActionIfOnline("TOGGLE_RIGHT_DOOR")
    }

    fun toggleLeftLight() {
        soundEngine.triggerHaptic(18L, 80)
        _gameState.update { state ->
            if (state.powerPercent <= 0f) return@update state
            state.copy(leftLightOn = !state.leftLightOn, rightLightOn = false)
        }
        sendActionIfOnline("TOGGLE_LEFT_LIGHT")
    }

    fun toggleRightLight() {
        soundEngine.triggerHaptic(18L, 80)
        _gameState.update { state ->
            if (state.powerPercent <= 0f) return@update state
            state.copy(rightLightOn = !state.rightLightOn, leftLightOn = false)
        }
        sendActionIfOnline("TOGGLE_RIGHT_LIGHT")
    }

    fun toggleCameraTablet() {
        soundEngine.playCameraSwitchBlip()
        _gameState.update { state ->
            // Monitor remains accessible even on critical power if Night Vision is toggled
            state.copy(cameraTabletOpen = !state.cameraTabletOpen)
        }
    }

    fun toggleNightVision() {
        soundEngine.playCameraSwitchBlip()
        _gameState.update { state ->
            state.copy(nightVisionActive = !state.nightVisionActive)
        }
    }

    fun selectCamera(camId: String) {
        soundEngine.playCameraSwitchBlip()
        _gameState.update { state ->
            val updatedTasks = advanceTask(state.roleTasks, "sec_cam_scan", 0.34f)
            state.copy(selectedCamId = camId, roleTasks = updatedTasks)
        }
        sendActionIfOnline("SWITCH_CAM", targetId = camId)
    }

    fun windMusicBox() {
        soundEngine.triggerHaptic(24L, 110)
        _gameState.update { state ->
            val nextBox = (state.musicBoxPercent + 18f).coerceAtMost(100f)
            val updatedTasks = advanceTask(state.roleTasks, "sec_music_box", 0.34f)
            state.copy(
                musicBoxPercent = nextBox,
                roleTasks = updatedTasks,
                activeThreatAlert = if (nextBox > 65f && state.activeThreatAlert?.contains("Music Box") == true) {
                    null
                } else {
                    state.activeThreatAlert
                },
            )
        }
        sendActionIfOnline("WIND_MUSIC_BOX")
    }

    fun submitSecurityCode(entered: String) {
        val current = _gameState.value
        val expected = current.activeSecurityCode ?: return
        if (entered.trim() == expected) {
            soundEngine.playAlertPing()
            _gameState.update { state ->
                state.copy(
                    activeSecurityCode = null,
                    securityCodeSecondsLeft = 0,
                    roleTasks = advanceTask(state.roleTasks, "sec_survive", 0.5f),
                    activeThreatAlert = "Security Code $expected verified!",
                )
            }
            sendActionIfOnline("SECURITY_CODE_OK", targetId = expected)
        } else {
            soundEngine.playJumpscareStinger()
            _gameState.update { state ->
                state.copy(
                    powerPercent = (state.powerPercent - 4f).coerceAtLeast(0f),
                    activeThreatAlert = "INVALID CODE — Security drain -4%!",
                )
            }
        }
    }

    fun triggerAudioLure() {
        val stateNow = _gameState.value
        val cam = stateNow.selectedCamId
        val eff = stateNow.audioLureEfficiency
        soundEngine.playAlertPing()
        _gameState.update { state ->
            val lureChance = (eff / 100f).coerceIn(0.25f, 0.9f)
            val updatedAnimatronics = state.animatronics.map { anim ->
                if (anim.id != "foxy" && Random.nextFloat() < lureChance) {
                    anim.copy(
                        camId = cam,
                        distanceToOffice = (anim.distanceToOffice - 0.28f).coerceAtLeast(0.1f),
                        isStalled = true,
                    )
                } else {
                    anim
                }
            }
            state.copy(
                animatronics = updatedAnimatronics,
                audioLureEfficiency = (state.audioLureEfficiency - 18).coerceAtLeast(25),
                roleTasks = advanceTask(state.roleTasks, "jan_lure", 0.5f),
                activeThreatAlert = "Audio lure played on $cam (${eff}% effectiveness)",
            )
        }
        appendCommsLog(stateNow.localPlayer.callsign, "Triggered audio lure on $cam")
        sendActionIfOnline("AUDIO_LURE", targetId = cam)
    }

    fun shockEndo() {
        val stateNow = _gameState.value
        if (stateNow.powerPercent < stateNow.endoShockCost) {
            _gameState.update { it.copy(activeThreatAlert = "Insufficient power for Endo-01 shock!") }
            return
        }
        soundEngine.playShockZap()
        _gameState.update { state ->
            state.copy(
                powerPercent = (state.powerPercent - state.endoShockCost).coerceAtLeast(0f),
                endoProximity = 0.08f,
                endoShockCost = (state.endoShockCost + 1.5f).coerceAtMost(12f),
                roleTasks = advanceTask(state.roleTasks, "bks_endo", 0.5f),
                activeThreatAlert = "Endo-01 shocked back from X marker (-${state.endoShockCost.toInt()}% PWR)",
            )
        }
        sendActionIfOnline("SHOCK_ENDO")
    }

    fun rebootOfflineSystem() {
        soundEngine.playCameraSwitchBlip()
        _gameState.update { state ->
            val remaining = (state.systemsOfflineCount - 1).coerceAtLeast(0)
            state.copy(
                systemsOfflineCount = remaining,
                cameraJammedUntilMs = if (remaining == 0) 0L else state.cameraJammedUntilMs,
                roleTasks = advanceTask(state.roleTasks, "bks_node", 0.35f),
                activeThreatAlert = if (remaining == 0) {
                    "All facility relays online!"
                } else {
                    "Rebooted relay ($remaining offline remaining)"
                },
            )
        }
        sendActionIfOnline("REBOOT_SYSTEM")
    }

    fun routeReservePowerToMain() {
        val stateNow = _gameState.value
        if (stateNow.partsOverheated) {
            _gameState.update { it.copy(activeThreatAlert = "P&S Overheated! Vent heat before routing power.") }
            return
        }
        if (stateNow.reservePowerPercent < 10f) {
            _gameState.update { it.copy(activeThreatAlert = "Reserve cell depleted! Solve cipher to recharge.") }
            return
        }
        soundEngine.triggerHaptic(30L, 130)
        _gameState.update { state ->
            val nextTemp = (state.partsTempCelsius + 19f).coerceAtMost(140f)
            val overheated = nextTemp >= 120f
            state.copy(
                powerPercent = (state.powerPercent + 10f).coerceAtMost(100f),
                reservePowerPercent = (state.reservePowerPercent - 10f).coerceAtLeast(0f),
                partsTempCelsius = nextTemp,
                partsOverheated = overheated,
                roleTasks = advanceTask(state.roleTasks, "ps_relay", 0.35f),
                activeThreatAlert = if (overheated) {
                    "THERMAL ALARM: Parts & Service reached ${nextTemp.toInt()}°C!"
                } else {
                    "Routed +10% reserve power to facility grid"
                },
            )
        }
        sendActionIfOnline("ROUTE_RESERVE_POWER")
    }

    fun ventPartsHeat() {
        soundEngine.triggerHaptic(22L, 90)
        _gameState.update { state ->
            val cooled = (state.partsTempCelsius - 28f).coerceAtLeast(32f)
            state.copy(
                partsTempCelsius = cooled,
                partsOverheated = cooled >= 120f,
                roleTasks = advanceTask(state.roleTasks, "ps_temp", 0.5f),
                activeThreatAlert = "Parts & Service vented to ${cooled.toInt()}°C",
            )
        }
    }

    fun submitTerminalCipher(guess: String) {
        val stateNow = _gameState.value
        val cleaned = guess.trim().uppercase()
        if (cleaned == stateNow.cipherTargetWord) {
            soundEngine.playAlertPing()
            _gameState.update { state ->
                state.copy(
                    reservePowerPercent = (state.reservePowerPercent + 25f).coerceAtMost(100f),
                    janitorOxygen = (state.janitorOxygen + 35f).coerceAtMost(100f),
                    cipherTargetWord = cipherBank.filter { it != state.cipherTargetWord }.random(),
                    roleTasks = advanceTask(state.roleTasks, "ps_breaker", 0.5f),
                    activeThreatAlert = "Cipher accepted: +25% Reserve Power & +35% O2!",
                )
            }
            sendActionIfOnline("CIPHER_SOLVED")
        } else {
            soundEngine.triggerHaptic(40L, 140)
            _gameState.update { it.copy(activeThreatAlert = "Cipher mismatch — enter '${it.cipherTargetWord}'") }
        }
    }

    fun toggleJanitorMask() {
        soundEngine.triggerHaptic(25L, 110)
        _gameState.update { state ->
            val next = !state.janitorMaskClosed
            state.copy(
                janitorMaskClosed = next,
                roleTasks = advanceTask(state.roleTasks, "jan_mask", 0.5f),
            )
        }
        sendActionIfOnline("TOGGLE_MASK")
    }

    fun replenishJanitorOxygen() {
        soundEngine.triggerHaptic(24L, 100)
        _gameState.update { state ->
            state.copy(
                janitorOxygen = (state.janitorOxygen + 28f).coerceAtMost(100f),
                roleTasks = advanceTask(state.roleTasks, "jan_oxy", 0.5f),
                activeThreatAlert = "Golden Suit oxygen replenished",
            )
        }
    }

    fun toggleJanitorMotionSensor() {
        soundEngine.playCameraSwitchBlip()
        _gameState.update { state ->
            state.copy(janitorMotionSensorOn = !state.janitorMotionSensorOn)
        }
    }

    fun purpleGuySabotage(type: String) {
        val stateNow = _gameState.value
        if (stateNow.purpleOrbs <= 0) {
            _gameState.update { it.copy(activeThreatAlert = "No Purple Orbs left — wait for next hour!") }
            return
        }
        soundEngine.playShockZap()
        _gameState.update { state ->
            var nextPower = state.powerPercent
            var jammedUntil = state.cameraJammedUntilMs
            var nextCode = state.activeSecurityCode
            var codeTimer = state.securityCodeSecondsLeft
            var updatedAnims = state.animatronics
            val alert = when (type) {
                "JAM" -> {
                    jammedUntil = System.currentTimeMillis() + 7_000L
                    "PURPLE GUY: CCTV network jammed for 7s!"
                }
                "CODE" -> {
                    nextCode = (1000..9999).random().toString()
                    codeTimer = 14
                    "PURPLE GUY: Injected Security Code [$nextCode]!"
                }
                else -> {
                    nextPower = (nextPower - 6f).coerceAtLeast(0f)
                    updatedAnims = state.animatronics.map { a ->
                        val nd = (a.distanceToOffice + 0.18f).coerceAtMost(0.95f)
                        a.copy(distanceToOffice = nd, camId = camForProgress(a.id, nd))
                    }
                    "PURPLE GUY: Door power drained (-6%) & animatronics surged!"
                }
            }
            state.copy(
                purpleOrbs = (state.purpleOrbs - 1).coerceAtLeast(0),
                powerPercent = nextPower,
                cameraJammedUntilMs = jammedUntil,
                activeSecurityCode = nextCode,
                securityCodeSecondsLeft = codeTimer,
                animatronics = updatedAnims,
                roleTasks = advanceTask(state.roleTasks, "pg_jam", 0.5f),
                activeThreatAlert = alert,
            )
        }
        sendActionIfOnline("PG_SABOTAGE", targetId = type)
    }

    fun performRoleInteractAction() {
        val stateNow = _gameState.value
        val role = RoleType.entries.firstOrNull { it.name == stateNow.localPlayer.role }
            ?: RoleType.SECURITY_GUARD

        when (role) {
            RoleType.SECURITY_GUARD -> windMusicBox()
            RoleType.PARTS_AND_SERVICE -> routeReservePowerToMain()
            RoleType.BACKSTAGE -> {
                soundEngine.triggerHaptic(35L, 150)
                _gameState.update { state ->
                    val nextPower = (state.powerPercent + 7f).coerceAtMost(100f)
                    state.copy(
                        powerPercent = nextPower,
                        roleTasks = advanceTask(state.roleTasks, "bks_gen", 0.35f),
                        activeThreatAlert = "Backstage generator cranked (+7% Power)",
                    )
                }
                sendActionIfOnline("CRANK_GENERATOR")
            }
            RoleType.JANITOR -> replenishJanitorOxygen()
            RoleType.PURPLE_GUY -> purpleGuySabotage("SURGE")
            RoleType.SPECTATOR -> {
                soundEngine.playAlertPing()
                _gameState.update { state ->
                    state.copy(
                        roleTasks = advanceTask(state.roleTasks, "spec_watch", 0.5f),
                        activeThreatAlert = "Spectator logged telemetry ping",
                    )
                }
            }
        }
    }

    fun sendQuickCallout(message: String) {
        soundEngine.playAlertPing()
        val callsign = _gameState.value.localPlayer.callsign
        appendCommsLog(callsign, message, isAlert = true)
        sendActionIfOnline("QUICK_CALLOUT", message = message)
    }

    fun startVoiceTransmit() {
        if (_micPermissionState.value != MicPermissionState.GRANTED) {
            _showMicRationaleDialog.value = true
            return
        }
        voiceController.startTransmit { level, base64Pcm ->
            _gameState.update { state ->
                state.copy(localPlayer = state.localPlayer.copy(isSpeaking = true))
            }
            if (!_gameState.value.isOfflinePractice) {
                socketClient.sendVoiceFrame(
                    VoiceFramePayload(
                        playerId = _gameState.value.localPlayer.playerId,
                        callsign = _gameState.value.localPlayer.callsign,
                        level = level,
                        pcmBase64 = base64Pcm,
                    ),
                )
            }
        }
    }

    fun stopVoiceTransmit() {
        voiceController.stopTransmit()
        _gameState.update { state ->
            state.copy(localPlayer = state.localPlayer.copy(isSpeaking = false))
        }
    }

    fun toggleVoiceMute() {
        if (voiceState.value.isCapturing) {
            stopVoiceTransmit()
        } else {
            startVoiceTransmit()
        }
    }

    fun toggleSpeakerphone() {
        val next = !voiceState.value.isSpeakerphone
        voiceController.setSpeakerphone(next)
        viewModelScope.launch {
            val s = _settings.value
            settingsStore.updateAudioAndControlPrefs(
                pushToTalk = s.pushToTalkEnabled,
                speakerphone = next,
                haptics = s.hapticsEnabled,
                hudScale = s.hudScale,
            )
        }
    }

    private fun advanceTask(tasks: List<RoleTask>, taskId: String, delta: Float): List<RoleTask> {
        return tasks.map { task ->
            if (task.id == taskId && !task.isCompleted) {
                val next = (task.progress + delta).coerceAtMost(1f)
                task.copy(progress = next, isCompleted = next >= 1f)
            } else {
                task
            }
        }
    }

    private fun sendActionIfOnline(action: String, targetId: String = "", message: String = "") {
        if (!_gameState.value.isOfflinePractice) {
            socketClient.sendRoomAction(
                RoomActionPayload(action = action, targetId = targetId, message = message),
            )
        }
    }

    private fun handleServerEvent(event: ServerEvent) {
        when (event) {
            is ServerEvent.RoomSnapshotReceived -> {
                val snap = event.snapshot
                val localId = _gameState.value.localPlayer.playerId
                val updatedLocal = snap.players.firstOrNull { it.playerId == localId }
                    ?: _gameState.value.localPlayer
                val others = snap.players.filter { it.playerId != localId }
                _gameState.update { state ->
                    state.copy(
                        roomCode = snap.roomCode,
                        nightNumber = snap.nightNumber.coerceIn(1, 7),
                        hour = snap.hour,
                        powerPercent = snap.powerPercent,
                        leftDoorClosed = snap.leftDoorClosed,
                        rightDoorClosed = snap.rightDoorClosed,
                        leftLightOn = snap.leftLightOn,
                        rightLightOn = snap.rightLightOn,
                        activeThreatAlert = snap.activeAlert,
                        isPublicLobby = snap.isPublicLobby,
                        shuffleRoles = snap.shuffleRoles,
                        purpleGuyStrength = snap.purpleGuyStrength,
                        musicBoxPercent = snap.musicBoxPercent,
                        partsTempCelsius = snap.partsTempCelsius,
                        endoProximity = snap.endoProximity,
                        janitorOxygen = snap.janitorOxygen,
                        localPlayer = updatedLocal,
                        teammates = others,
                        animatronics = snap.animatronics.ifEmpty { state.animatronics },
                    )
                }
                if (snap.isMatchActive && _currentScreen.value == AppScreen.LOBBY) {
                    _currentScreen.value = AppScreen.GAMEPLAY
                }
            }
            is ServerEvent.PlayerUpdated -> {
                val p = event.player
                if (p.playerId == _gameState.value.localPlayer.playerId) return
                _gameState.update { state ->
                    val existing = state.teammates.filterNot { it.playerId == p.playerId } + p
                    state.copy(teammates = existing)
                }
            }
            is ServerEvent.ActionBroadcast -> {
                val act = event.payload
                val senderName = _gameState.value.teammates
                    .firstOrNull { it.playerId == event.senderId }?.callsign ?: "Teammate"
                if (act.action == "QUICK_CALLOUT" && act.message.isNotBlank()) {
                    appendCommsLog(senderName, act.message, isAlert = true)
                    soundEngine.playAlertPing()
                } else if (act.action == "LOBBY_CHAT" && act.message.isNotBlank()) {
                    _gameState.update { state ->
                        val updated = (state.lobbyChat + CommsLogEntry(System.currentTimeMillis(), senderName, act.message)).takeLast(20)
                        state.copy(lobbyChat = updated)
                    }
                }
            }
            is ServerEvent.VoiceReceived -> {
                val voice = event.payload
                _gameState.update { state ->
                    val updatedMates = state.teammates.map {
                        if (it.playerId == voice.playerId) it.copy(isSpeaking = voice.level > 0.05f) else it
                    }
                    state.copy(teammates = updatedMates)
                }
            }
            is ServerEvent.SystemNotice -> {
                appendCommsLog("SERVER", event.message)
            }
        }
    }

    private fun startOfflineSimulationLoop() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                val state = _gameState.value
                if (state.outcome != MatchOutcome.ONGOING) break

                val nightSpec = FacilityNights.specFor(state.nightNumber)
                val nextSeconds = state.nightElapsedSeconds + 1
                val nextHour = (nextSeconds / nightSpec.hourDurationSeconds).coerceAtMost(6)
                val crossedNewHour = nextHour > state.hour

                val role = RoleType.entries.firstOrNull { it.name == state.localPlayer.role }
                    ?: RoleType.SECURITY_GUARD

                // Power drain scales by usage bars and night drain multiplier
                val drainPerSec = (0.18f * state.usageLevelBars) * nightSpec.powerDrainMultiplier
                val nextPower = if (role == RoleType.SPECTATOR) {
                    state.powerPercent
                } else {
                    (state.powerPercent - drainPerSec).coerceAtLeast(0f)
                }

                // Victory at 6:00 AM
                if (nextHour >= 6) {
                    soundEngine.playAlertPing()
                    viewModelScope.launch {
                        settingsStore.recordNightResult(state.nightNumber, victory = true)
                    }
                    _gameState.update {
                        it.copy(
                            nightElapsedSeconds = nextSeconds,
                            hour = 6,
                            powerPercent = nextPower,
                            outcome = MatchOutcome.VICTORY_6AM,
                            activeThreatAlert = "6:00 AM — ${nightSpec.title.uppercase()} SURVIVED!",
                        )
                    }
                    break
                }

                // Blackout defeat
                if (nextPower <= 0f) {
                    soundEngine.playJumpscareStinger()
                    viewModelScope.launch {
                        settingsStore.recordNightResult(state.nightNumber, victory = false)
                    }
                    _gameState.update {
                        it.copy(
                            powerPercent = 0f,
                            leftDoorClosed = false,
                            rightDoorClosed = false,
                            leftLightOn = false,
                            rightLightOn = false,
                            cameraTabletOpen = false,
                            outcome = MatchOutcome.POWER_OUTAGE_DEFEAT,
                            jumpscareAnimatronic = "Freddy Fazbear",
                            activeThreatAlert = "FACILITY POWER EXHAUSTED!",
                        )
                    }
                    break
                }

                // Role-specific hazard ticks
                val nextMusicBox = if (state.nightNumber >= 2) {
                    (state.musicBoxPercent - (1.1f + state.nightNumber * 0.25f)).coerceAtLeast(0f)
                } else {
                    state.musicBoxPercent
                }

                val nextPartsTemp = (state.partsTempCelsius - 0.8f).coerceAtLeast(34f)
                val nextOverheated = if (nextPartsTemp < 95f) false else state.partsOverheated

                val nextEndoProx = if (state.nightNumber >= 3 && role != RoleType.SPECTATOR) {
                    (state.endoProximity + 0.018f + (state.nightNumber * 0.005f)).coerceAtMost(1.0f)
                } else {
                    state.endoProximity
                }

                val nextOxygen = if (role == RoleType.JANITOR && state.janitorMaskClosed) {
                    (state.janitorOxygen - 3.2f).coerceAtLeast(0f)
                } else {
                    (state.janitorOxygen + 0.6f).coerceAtMost(100f)
                }

                val hasClosetThreat = state.animatronics.any { it.camId == "CAM_3" || it.distanceToOffice >= 0.7f }
                val nextExposure = if (role == RoleType.JANITOR && hasClosetThreat && !state.janitorMaskClosed) {
                    (state.janitorExposure + 4.5f).coerceAtMost(100f)
                } else {
                    (state.janitorExposure - 3f).coerceAtLeast(0f)
                }

                // Periodic Security Code prompt on Night 3+
                var nextCode = state.activeSecurityCode
                var nextCodeSec = state.securityCodeSecondsLeft
                if (role == RoleType.SECURITY_GUARD && state.nightNumber >= 3 && nextCode == null && nextSeconds % 32 == 0) {
                    nextCode = (1000..9999).random().toString()
                    nextCodeSec = 16
                    soundEngine.playAlertPing()
                } else if (nextCode != null) {
                    nextCodeSec = (nextCodeSec - 1).coerceAtLeast(0)
                }

                val nextLureEff = if (nextSeconds % 6 == 0) {
                    (state.audioLureEfficiency + 6).coerceAtMost(100)
                } else {
                    state.audioLureEfficiency
                }

                val nextOrbs = if (crossedNewHour) (state.purpleOrbs + 1).coerceAtMost(6) else state.purpleOrbs

                // Animatronic movement every 4 seconds (3s on Night 6–7)
                val moveCadence = if (state.nightNumber >= 6) 3 else 4
                var triggeredJumpscare: String? = null
                var alertMsg = state.activeThreatAlert

                if (nextCode != null && nextCodeSec == 0) {
                    triggeredJumpscare = "Security Breach (Unanswered Code)"
                } else if (role == RoleType.JANITOR && nextExposure >= 100f) {
                    triggeredJumpscare = "Golden Freddy (Closet Exposure)"
                } else if (role == RoleType.BACKSTAGE && nextEndoProx >= 1.0f) {
                    triggeredJumpscare = "Prototype Endo-01"
                } else if (nextMusicBox <= 0f && state.nightNumber >= 2 && role == RoleType.SECURITY_GUARD) {
                    alertMsg = "MUSIC BOX UNWOUND — Freddy rushing!"
                }

                val updatedAnimatronics = if (triggeredJumpscare == null && nextSeconds % moveCadence == 0 && role != RoleType.SPECTATOR) {
                    val aggression = nightSpec.aggressionFactor + (nextHour * 0.035f)
                    state.animatronics.map { anim ->
                        if (anim.isStalled) {
                            anim.copy(isStalled = false)
                        } else if (Random.nextFloat() < aggression) {
                            val step = 0.20f + (state.nightNumber * 0.015f)
                            val nextDist = (anim.distanceToOffice + step).coerceAtMost(1.0f)
                            val nextCam = camForProgress(anim.id, nextDist)
                            if (nextDist >= 1.0f) {
                                val blockedByLeft = (anim.id == "bonnie" || anim.id == "foxy") && state.leftDoorClosed
                                val blockedByRight = (anim.id == "chica" || anim.id == "freddy") && state.rightDoorClosed
                                val blockedByMask = role == RoleType.JANITOR && state.janitorMaskClosed
                                val isPurpleGuy = role == RoleType.PURPLE_GUY
                                if (blockedByLeft || blockedByRight || blockedByMask || isPurpleGuy) {
                                    alertMsg = "${anim.name} repelled at barrier!"
                                    anim.copy(distanceToOffice = 0.30f, camId = camForProgress(anim.id, 0.30f))
                                } else {
                                    triggeredJumpscare = anim.name
                                    anim.copy(distanceToOffice = 1.0f, camId = nextCam)
                                }
                            } else {
                                if (nextDist >= 0.72f) {
                                    alertMsg = "WARNING: ${anim.name} spotted near $nextCam!"
                                }
                                anim.copy(distanceToOffice = nextDist, camId = nextCam)
                            }
                        } else {
                            anim
                        }
                    }
                } else {
                    state.animatronics
                }

                if (triggeredJumpscare != null) {
                    soundEngine.playJumpscareStinger()
                    viewModelScope.launch {
                        settingsStore.recordNightResult(state.nightNumber, victory = false)
                    }
                    _gameState.update {
                        it.copy(
                            nightElapsedSeconds = nextSeconds,
                            hour = nextHour,
                            powerPercent = nextPower,
                            animatronics = updatedAnimatronics,
                            cameraTabletOpen = false,
                            jumpscareAnimatronic = triggeredJumpscare,
                            outcome = MatchOutcome.JUMPSCARE_DEFEAT,
                            activeThreatAlert = "BREACH: $triggeredJumpscare!",
                        )
                    }
                    break
                }

                _gameState.update {
                    it.copy(
                        nightElapsedSeconds = nextSeconds,
                        hour = nextHour,
                        powerPercent = nextPower,
                        musicBoxPercent = nextMusicBox,
                        partsTempCelsius = nextPartsTemp,
                        partsOverheated = nextOverheated,
                        endoProximity = nextEndoProx,
                        janitorOxygen = nextOxygen,
                        janitorExposure = nextExposure,
                        activeSecurityCode = nextCode,
                        securityCodeSecondsLeft = nextCodeSec,
                        audioLureEfficiency = nextLureEff,
                        purpleOrbs = nextOrbs,
                        animatronics = updatedAnimatronics,
                        activeThreatAlert = alertMsg,
                    )
                }
            }
        }
    }

    private fun camForProgress(id: String, dist: Float): String {
        return when (id) {
            "bonnie" -> when {
                dist < 0.3f -> "CAM_1B"
                dist < 0.55f -> "CAM_5"
                dist < 0.8f -> "CAM_2A"
                else -> "CAM_2B"
            }
            "chica" -> when {
                dist < 0.3f -> "CAM_1B"
                dist < 0.55f -> "CAM_6"
                dist < 0.8f -> "CAM_4A"
                else -> "CAM_4B"
            }
            "foxy" -> when {
                dist < 0.5f -> "CAM_1C"
                else -> "CAM_2A"
            }
            else -> when {
                dist < 0.35f -> "CAM_1A"
                dist < 0.65f -> "CAM_1B"
                dist < 0.85f -> "CAM_4A"
                else -> "CAM_4B"
            }
        }
    }

    private fun appendCommsLog(sender: String, text: String, isAlert: Boolean = false) {
        _gameState.update { state ->
            val updated = (state.commsFeed + CommsLogEntry(System.currentTimeMillis(), sender, text, isAlert))
                .takeLast(12)
            state.copy(commsFeed = updated)
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
        socketClient.disconnect()
        voiceController.release()
    }
}
