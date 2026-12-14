package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.FnafOnlineViewModel
import com.example.permissions.PermissionManager
import com.example.ui.components.MicPermissionDialog
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.FnafOnlineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FnafOnlineTheme {
                val vm: FnafOnlineViewModel = viewModel()
                val context = LocalContext.current
                val activity = context as? Activity

                val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
                val settings by vm.settings.collectAsStateWithLifecycle()
                val gameState by vm.gameState.collectAsStateWithLifecycle()
                val connectionStatus by vm.connectionStatus.collectAsStateWithLifecycle()
                val connectionError by vm.connectionError.collectAsStateWithLifecycle()
                val latencyMs by vm.latencyMs.collectAsStateWithLifecycle()
                val voiceState by vm.voiceState.collectAsStateWithLifecycle()
                val micPermissionState by vm.micPermissionState.collectAsStateWithLifecycle()
                val showMicDialog by vm.showMicRationaleDialog.collectAsStateWithLifecycle()
                val showSafetyNotice by vm.showSafetyNotice.collectAsStateWithLifecycle()

                val micPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { granted ->
                    vm.markMicPrompted(activity, granted)
                }

                LaunchedEffect(Unit) {
                    vm.refreshMicPermission(activity)
                }

                when (currentScreen) {
                    AppScreen.TITLE -> {
                        TitleScreen(
                            settings = settings,
                            connectionStatus = connectionStatus,
                            showSafetyNotice = showSafetyNotice,
                            onDismissSafetyNotice = { vm.dismissSafetyNotice() },
                            onOpenLobby = { vm.navigateTo(AppScreen.LOBBY) },
                            onStartSoloShift = { vm.startOfflineSoloShift() },
                            onOpenSettings = { vm.navigateTo(AppScreen.SETTINGS) },
                            onOpenCredits = { vm.navigateTo(AppScreen.CREDITS) },
                        )
                    }

                    AppScreen.LOBBY -> {
                        LobbyScreen(
                            gameState = gameState,
                            settings = settings,
                            connectionStatus = connectionStatus,
                            connectionError = connectionError,
                            latencyMs = latencyMs,
                            onBack = { vm.navigateTo(AppScreen.TITLE) },
                            onOpenSettings = { vm.navigateTo(AppScreen.SETTINGS) },
                            onUpdateRoomAndConnect = { callsign, url, room, create ->
                                vm.updateConnectionPreferences(callsign, url, room)
                                vm.connectCrossPlayLobby(createRoom = create)
                            },
                            onDisconnect = { vm.disconnectServer() },
                            onSetLobbyVisibility = { isPub, pwd -> vm.setLobbyVisibility(isPub, pwd) },
                            onSelectLanguage = { vm.selectLobbyLanguage(it) },
                            onToggleShuffleRoles = { vm.toggleShuffleRoles() },
                            onSetPurpleGuyStrength = { vm.setPurpleGuyStrength(it) },
                            onSendLobbyChat = { vm.sendLobbyChat(it) },
                            onSelectRole = { vm.selectRole(it) },
                            onSelectMode = { vm.selectGameMode(it) },
                            onSelectNight = { vm.selectNight(it) },
                            onToggleReady = { vm.toggleReady() },
                            onStartMatch = { vm.startMultiplayerMatch() },
                            onStartSoloPractice = { vm.startOfflineSoloShift() },
                        )
                    }

                    AppScreen.GAMEPLAY -> {
                        GamePlayScreen(
                            gameState = gameState,
                            settings = settings,
                            connectionStatus = connectionStatus,
                            latencyMs = latencyMs,
                            voiceState = voiceState,
                            micPermissionState = micPermissionState,
                            onExitToLobby = { vm.exitGameplayToLobby() },
                            onRetryShift = { vm.startOfflineSoloShift() },
                            onNextNight = { nextNight ->
                                vm.selectNight(nextNight)
                                vm.startOfflineSoloShift()
                            },
                            onJoystickMove = { dx, dy -> vm.updateJoystickVector(dx, dy) },
                            onToggleLeftDoor = { vm.toggleLeftDoor() },
                            onToggleRightDoor = { vm.toggleRightDoor() },
                            onToggleLeftLight = { vm.toggleLeftLight() },
                            onToggleRightLight = { vm.toggleRightLight() },
                            onToggleFlashlight = { vm.toggleFlashlight() },
                            onToggleCameraTablet = { vm.toggleCameraTablet() },
                            onToggleNightVision = { vm.toggleNightVision() },
                            onSelectCam = { vm.selectCamera(it) },
                            onTriggerAudioLure = { vm.triggerAudioLure() },
                            onRoleInteract = { vm.performRoleInteractAction() },
                            onWindMusicBox = { vm.windMusicBox() },
                            onSubmitSecurityCode = { vm.submitSecurityCode(it) },
                            onVentHeat = { vm.ventPartsHeat() },
                            onSubmitCipher = { vm.submitTerminalCipher(it) },
                            onShockEndo = { vm.shockEndo() },
                            onRebootSystem = { vm.rebootOfflineSystem() },
                            onToggleMask = { vm.toggleJanitorMask() },
                            onToggleMotionSensor = { vm.toggleJanitorMotionSensor() },
                            onPurpleGuyAction = { vm.purpleGuySabotage(it) },
                            onQuickCallout = { vm.sendQuickCallout(it) },
                            onStartPtt = { vm.startVoiceTransmit() },
                            onStopPtt = { vm.stopVoiceTransmit() },
                            onToggleMute = { vm.toggleVoiceMute() },
                            onToggleSpeakerphone = { vm.toggleSpeakerphone() },
                            onRequestMicPermission = { vm.openMicRationaleDialog() },
                        )
                    }

                    AppScreen.SETTINGS -> {
                        SettingsScreen(
                            settings = settings,
                            micPermissionState = micPermissionState,
                            onBack = { vm.navigateTo(AppScreen.TITLE) },
                            onSaveConnection = { callsign, url, room ->
                                vm.updateConnectionPreferences(callsign, url, room)
                            },
                            onSaveAudioAndControls = { ptt, speaker, haptics, scale ->
                                vm.updateAudioAndControlPreferences(ptt, speaker, haptics, scale)
                            },
                            onSaveAccessibilityAndProgression = { noFlash, noStatic, calmAudio, noVoiceSfx, unlockAll ->
                                vm.updateAccessibilityAndProgression(noFlash, noStatic, calmAudio, noVoiceSfx, unlockAll)
                            },
                            onRequestMicPermission = { vm.openMicRationaleDialog() },
                            onOpenAppSettings = { PermissionManager.openAppSettings(context) },
                        )
                    }

                    AppScreen.CREDITS -> {
                        CreditsScreen(
                            onBack = { vm.navigateTo(AppScreen.TITLE) },
                        )
                    }
                }

                if (showMicDialog) {
                    MicPermissionDialog(
                        permissionState = micPermissionState,
                        onRequestPermission = {
                            vm.dismissMicRationaleDialog()
                            micPermissionLauncher.launch(PermissionManager.MIC_PERMISSION)
                        },
                        onOpenSettings = {
                            vm.dismissMicRationaleDialog()
                            PermissionManager.openAppSettings(context)
                        },
                        onDismiss = { vm.dismissMicRationaleDialog() },
                    )
                }
            }
        }
    }
}
