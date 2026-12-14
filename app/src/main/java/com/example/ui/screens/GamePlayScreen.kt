package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.VoiceCommsState
import com.example.game.FacilityNights
import com.example.game.GameSessionState
import com.example.game.MatchOutcome
import com.example.network.ConnectionStatus
import com.example.network.RoleType
import com.example.network.UserSettings
import com.example.permissions.MicPermissionState
import com.example.ui.components.CameraTabletOverlay
import com.example.ui.components.CrtOverlay
import com.example.ui.components.TacticalActionPad
import com.example.ui.components.VirtualJoystick
import com.example.ui.components.VoicePttHudWidget
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.AmberPower
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DimSilver
import com.example.ui.theme.GhostWhite
import com.example.ui.theme.MonitorSlate
import com.example.ui.theme.PanelSteel
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.PurpleGuyViolet

@Composable
fun GamePlayScreen(
    gameState: GameSessionState,
    settings: UserSettings,
    connectionStatus: ConnectionStatus,
    latencyMs: Int,
    voiceState: VoiceCommsState,
    micPermissionState: MicPermissionState,
    onExitToLobby: () -> Unit,
    onRetryShift: () -> Unit,
    onNextNight: (Int) -> Unit,
    onJoystickMove: (dx: Float, dy: Float) -> Unit,
    onToggleLeftDoor: () -> Unit,
    onToggleRightDoor: () -> Unit,
    onToggleLeftLight: () -> Unit,
    onToggleRightLight: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleCameraTablet: () -> Unit,
    onToggleNightVision: () -> Unit,
    onSelectCam: (String) -> Unit,
    onTriggerAudioLure: () -> Unit,
    onRoleInteract: () -> Unit,
    onWindMusicBox: () -> Unit,
    onSubmitSecurityCode: (String) -> Unit,
    onVentHeat: () -> Unit,
    onSubmitCipher: (String) -> Unit,
    onShockEndo: () -> Unit,
    onRebootSystem: () -> Unit,
    onToggleMask: () -> Unit,
    onToggleMotionSensor: () -> Unit,
    onPurpleGuyAction: (String) -> Unit,
    onQuickCallout: (String) -> Unit,
    onStartPtt: () -> Unit,
    onStopPtt: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeakerphone: () -> Unit,
    onRequestMicPermission: () -> Unit,
) {
    BackHandler {
        if (gameState.cameraTabletOpen) {
            onToggleCameraTablet()
        } else {
            onExitToLobby()
        }
    }

    var showCipherDialog by remember { mutableStateOf(false) }
    var cipherGuess by remember { mutableStateOf("") }
    var codeInput by remember(gameState.activeSecurityCode) { mutableStateOf("") }

    val role = RoleType.entries.firstOrNull { it.name == gameState.localPlayer.role }
        ?: RoleType.SECURITY_GUARD

    val roomImage = when (role) {
        RoleType.SECURITY_GUARD, RoleType.SPECTATOR -> R.drawable.img_security_office_1797276706828
        RoleType.PARTS_AND_SERVICE -> R.drawable.img_parts_service_1797276707585
        RoleType.BACKSTAGE -> R.drawable.img_backstage_1797276707709
        RoleType.JANITOR, RoleType.PURPLE_GUY -> R.drawable.img_janitor_closet_1797276708217
    }

    val panX = (0.5f - gameState.localPlayer.posX) * 140f
    val panY = (0.5f - gameState.localPlayer.posY) * 60f
    val isJammed = System.currentTimeMillis() < gameState.cameraJammedUntilMs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBlack),
    ) {
        Image(
            painter = painterResource(roomImage),
            contentDescription = "${role.roomTitle} interior",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.18f
                    scaleY = 1.18f
                    translationX = panX
                    translationY = panY
                }
                .alpha(if (gameState.powerPercent <= 0f) 0.14f else 0.78f),
        )

        // Flashlight beam & hallway lights
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (gameState.localPlayer.flashlightOn && gameState.powerPercent > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55FFF3C4), Color.Transparent),
                        center = Offset(
                            size.width * gameState.localPlayer.posX,
                            size.height * gameState.localPlayer.posY,
                        ),
                        radius = size.minDimension * 0.42f,
                    ),
                    radius = size.minDimension * 0.42f,
                    center = Offset(
                        size.width * gameState.localPlayer.posX,
                        size.height * gameState.localPlayer.posY,
                    ),
                )
            }
            if (gameState.leftLightOn) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(AmberPower.copy(alpha = 0.35f), Color.Transparent),
                        startX = 0f,
                        endX = size.width * 0.25f,
                    ),
                )
            }
            if (gameState.rightLightOn) {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, AmberPower.copy(alpha = 0.35f)),
                        startX = size.width * 0.75f,
                        endX = size.width,
                    ),
                )
            }
        }

        // Janitor Golden Freddy Mask tint overlay when sealed
        if (role == RoleType.JANITOR && gameState.janitorMaskClosed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x881A1405))
                    .border(12.dp, AmberPower.copy(alpha = 0.35f)),
            )
        }

        // Steel blast door edge seals
        if (gameState.leftDoorClosed) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(24.dp)
                    .fillMaxHeight()
                    .background(CrimsonAlert.copy(alpha = 0.55f)),
            )
        }
        if (gameState.rightDoorClosed) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(24.dp)
                    .fillMaxHeight()
                    .background(CrimsonAlert.copy(alpha = 0.55f)),
            )
        }

        CrtOverlay(
            staticIntensity = 0.06f,
            disableStatic = settings.removeStatic,
            disableFlashing = settings.removeFlashing,
        )

        // Main Safe-Area HUD Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp),
        ) {
            // Top Status Bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Top-Left: Power & Usage + Role Vital Meter
                Surface(
                    color = MonitorSlate.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSteel),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val pwrColor = when {
                            gameState.powerPercent > 45f -> PhosphorGreen
                            gameState.powerPercent > 20f -> AmberPower
                            else -> CrimsonAlert
                        }
                        Text(
                            text = "POWER: ${gameState.powerPercent.toInt()}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = pwrColor,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("USAGE:", style = MaterialTheme.typography.labelSmall, color = DimSilver)
                            repeat(5) { idx ->
                                val active = idx < gameState.usageLevelBars
                                val barColor = when {
                                    !active -> PanelSteel
                                    idx < 2 -> PhosphorGreen
                                    idx < 4 -> AmberPower
                                    else -> CrimsonAlert
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 14.dp, height = 8.dp)
                                        .background(barColor, RoundedCornerShape(2.dp)),
                                )
                            }
                        }
                        val roleVital = when (role) {
                            RoleType.SECURITY_GUARD -> "MUSIC BOX: ${gameState.musicBoxPercent.toInt()}%"
                            RoleType.PARTS_AND_SERVICE -> "TEMP: ${gameState.partsTempCelsius.toInt()}°C • RES: ${gameState.reservePowerPercent.toInt()}%"
                            RoleType.BACKSTAGE -> "ENDO-01 PROX: ${(gameState.endoProximity * 100).toInt()}%"
                            RoleType.JANITOR -> "O2: ${gameState.janitorOxygen.toInt()}% • EXP: ${gameState.janitorExposure.toInt()}%"
                            RoleType.PURPLE_GUY -> "PURPLE ORBS: ${gameState.purpleOrbs} • STR ${gameState.purpleGuyStrength}"
                            RoleType.SPECTATOR -> "OBSERVATION TELEMETRY"
                        }
                        Text(roleVital, style = MaterialTheme.typography.labelSmall, color = AmberPower)
                    }
                }

                // Top-Center: Room Banner + Threat Alert
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                ) {
                    Surface(
                        color = MonitorSlate.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (gameState.isOfflinePractice) AmberPower else PhosphorGreen,
                        ),
                    ) {
                        Text(
                            text = if (gameState.isOfflinePractice) {
                                "OFFLINE SOLO • ${role.displayName.uppercase()} • ${role.roomTitle.uppercase()}"
                            } else {
                                "ROOM ${gameState.roomCode} • ${connectionStatus.label.uppercase()} (${latencyMs}ms) • ${role.shortCode}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = GhostWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }

                    if (!gameState.activeThreatAlert.isNullOrBlank()) {
                        Surface(
                            color = CrimsonAlert.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Threat alert",
                                    tint = GhostWhite,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = gameState.activeThreatAlert,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GhostWhite,
                                )
                            }
                        }
                    }
                }

                // Top-Right: Night 1..7 Clock & Exit Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val nightSpec = FacilityNights.specFor(gameState.nightNumber)
                    Surface(
                        color = MonitorSlate.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (nightSpec.isOvertimeNight) CrimsonAlert else BorderSteel,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text(
                                text = gameState.formattedClock,
                                style = MaterialTheme.typography.headlineMedium,
                                color = GhostWhite,
                            )
                            Text(
                                text = "NIGHT ${gameState.nightNumber} / 7",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (nightSpec.isOvertimeNight) CrimsonAlert else AmberPower,
                            )
                        }
                    }

                    IconButton(
                        onClick = onExitToLobby,
                        modifier = Modifier
                            .size(48.dp)
                            .background(MonitorSlate.copy(alpha = 0.86f), RoundedCornerShape(8.dp))
                            .border(1.dp, BorderSteel, RoundedCornerShape(8.dp))
                            .testTag("btn_exit_gameplay"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Exit shift to lobby",
                            tint = CrimsonAlert,
                        )
                    }
                }
            }

            // Left-Middle: Role Objectives Checklist + Quick Comms Strip
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(bottom = 110.dp)
                    .width(235.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    color = MonitorSlate.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSteel),
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "${role.shortCode} OBJECTIVES",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (role == RoleType.PURPLE_GUY) PurpleGuyViolet else PhosphorGreen,
                        )
                        gameState.roleTasks.forEach { task ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (task.isCompleted) {
                                        Icons.Filled.CheckCircle
                                    } else {
                                        Icons.Filled.RadioButtonUnchecked
                                    },
                                    contentDescription = task.title,
                                    tint = if (task.isCompleted) PhosphorGreen else DimSilver,
                                    modifier = Modifier.size(14.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (task.isCompleted) PhosphorGreen else GhostWhite,
                                        maxLines = 1,
                                    )
                                    LinearProgressIndicator(
                                        progress = { task.progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp),
                                        color = PhosphorGreen,
                                        trackColor = PanelSteel,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = { onQuickCallout("LEFT HALL THREAT!") },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("btn_callout_left"),
                    ) {
                        Text("L-HALL!", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onQuickCallout("RIGHT HALL THREAT!") },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("btn_callout_right"),
                    ) {
                        Text("R-HALL!", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Bottom-Left: Virtual Touch Joystick + Voice PTT Widget
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VirtualJoystick(
                    size = (120 * settings.hudScale).dp,
                    onVectorChange = onJoystickMove,
                )

                VoicePttHudWidget(
                    voiceState = voiceState,
                    micPermissionState = micPermissionState,
                    pushToTalkMode = settings.pushToTalkEnabled,
                    onStartPtt = onStartPtt,
                    onStopPtt = onStopPtt,
                    onToggleMute = onToggleMute,
                    onToggleSpeakerphone = onToggleSpeakerphone,
                    onRequestMicPermission = onRequestMicPermission,
                )
            }

            // Bottom-Right: Tactical Action Pad
            TacticalActionPad(
                role = role,
                gameState = gameState,
                hudScale = settings.hudScale,
                onToggleLeftDoor = onToggleLeftDoor,
                onToggleRightDoor = onToggleRightDoor,
                onToggleLeftLight = onToggleLeftLight,
                onToggleRightLight = onToggleRightLight,
                onToggleFlashlight = onToggleFlashlight,
                onToggleCamera = onToggleCameraTablet,
                onRoleInteract = onRoleInteract,
                onWindMusicBox = onWindMusicBox,
                onVentHeat = onVentHeat,
                onOpenCipherModal = { showCipherDialog = true },
                onShockEndo = onShockEndo,
                onRebootSystem = onRebootSystem,
                onToggleMask = onToggleMask,
                onToggleMotionSensor = onToggleMotionSensor,
                onPurpleGuyAction = onPurpleGuyAction,
                modifier = Modifier.align(Alignment.BottomEnd),
            )

            // Camera Tablet Modal Overlay
            if (gameState.cameraTabletOpen && gameState.outcome == MatchOutcome.ONGOING) {
                CameraTabletOverlay(
                    selectedCamId = gameState.selectedCamId,
                    animatronics = gameState.animatronics,
                    endoProximity = gameState.endoProximity,
                    audioLureEfficiency = gameState.audioLureEfficiency,
                    nightVisionActive = gameState.nightVisionActive,
                    isJammed = isJammed,
                    disableStatic = settings.removeStatic,
                    disableFlashing = settings.removeFlashing,
                    formattedClock = gameState.formattedClock,
                    powerPercent = gameState.powerPercent,
                    onSelectCam = onSelectCam,
                    onToggleNightVision = onToggleNightVision,
                    onTriggerAudioLure = onTriggerAudioLure,
                    onClose = onToggleCameraTablet,
                )
            }
        }

        // Security Code Popup (Night 3+ or Purple Guy sabotage)
        if (!gameState.activeSecurityCode.isNullOrBlank() && gameState.outcome == MatchOutcome.ONGOING) {
            AlertDialog(
                onDismissRequest = {},
                containerColor = MonitorSlate,
                titleContentColor = CrimsonAlert,
                textContentColor = GhostWhite,
                title = {
                    Text(
                        "SECURITY CODE REQUIRED (${gameState.securityCodeSecondsLeft}s)",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Authorize terminal code: ${gameState.activeSecurityCode}",
                            style = MaterialTheme.typography.titleLarge,
                            color = AmberPower,
                        )
                        OutlinedTextField(
                            value = codeInput,
                            onValueChange = { codeInput = it.take(4) },
                            label = { Text("Enter 4-Digit Code") },
                            singleLine = true,
                            modifier = Modifier.testTag("input_security_code"),
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onSubmitSecurityCode(codeInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                        modifier = Modifier.testTag("btn_submit_security_code"),
                    ) {
                        Text("VERIFY CODE")
                    }
                },
            )
        }

        // Parts & Service Terminal Cipher Modal
        if (showCipherDialog && gameState.outcome == MatchOutcome.ONGOING) {
            AlertDialog(
                onDismissRequest = { showCipherDialog = false },
                containerColor = MonitorSlate,
                titleContentColor = AmberPower,
                textContentColor = GhostWhite,
                title = { Text("TERMINAL RESERVE CIPHER", style = MaterialTheme.typography.headlineMedium) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Type override key '${gameState.cipherTargetWord}' to recharge +25% Reserve Power & +35% O2.",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        OutlinedTextField(
                            value = cipherGuess,
                            onValueChange = { cipherGuess = it.uppercase().take(5) },
                            label = { Text("5-Char Override Key") },
                            singleLine = true,
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onSubmitCipher(cipherGuess)
                            cipherGuess = ""
                            showCipherDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                    ) {
                        Text("EXECUTE OVERRIDE")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showCipherDialog = false }) { Text("CANCEL") }
                },
            )
        }

        // End-of-Shift Overlay (Victory 6 AM / Power Outage / Jumpscare)
        if (gameState.outcome != MatchOutcome.ONGOING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        when (gameState.outcome) {
                            MatchOutcome.VICTORY_6AM -> AbyssBlack.copy(alpha = 0.92f)
                            else -> CrimsonAlert.copy(alpha = 0.25f)
                        },
                    )
                    .background(AbyssBlack.copy(alpha = 0.78f))
                    .testTag("match_outcome_overlay"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = MonitorSlate,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        2.dp,
                        if (gameState.outcome == MatchOutcome.VICTORY_6AM) PhosphorGreen else CrimsonAlert,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val headline = when (gameState.outcome) {
                            MatchOutcome.VICTORY_6AM -> "6:00 AM — NIGHT ${gameState.nightNumber} COMPLETE!"
                            MatchOutcome.POWER_OUTAGE_DEFEAT -> "POWER OUTAGE — BLACKOUT"
                            MatchOutcome.JUMPSCARE_DEFEAT -> "BREACH: ${gameState.jumpscareAnimatronic?.uppercase() ?: "ANIMATRONIC"}!"
                            MatchOutcome.ONGOING -> ""
                        }
                        val sub = when (gameState.outcome) {
                            MatchOutcome.VICTORY_6AM -> "Survived Night ${gameState.nightNumber} with ${gameState.powerPercent.toInt()}% power remaining."
                            MatchOutcome.POWER_OUTAGE_DEFEAT -> "The facility went dark before 6 AM. Coordinate Backstage generator cranks & P&S reserve power."
                            MatchOutcome.JUMPSCARE_DEFEAT -> "Barrier or security check missed when the threat struck."
                            MatchOutcome.ONGOING -> ""
                        }

                        Text(
                            text = headline,
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (gameState.outcome == MatchOutcome.VICTORY_6AM) PhosphorGreen else CrimsonAlert,
                        )
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodyLarge,
                            color = GhostWhite,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (gameState.outcome == MatchOutcome.VICTORY_6AM && gameState.nightNumber < 7) {
                                Button(
                                    onClick = { onNextNight(gameState.nightNumber + 1) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberPower, contentColor = AbyssBlack),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_outcome_next_night"),
                                ) {
                                    Text("NEXT: NIGHT ${gameState.nightNumber + 1}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                            Button(
                                onClick = onRetryShift,
                                colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_outcome_retry"),
                            ) {
                                Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onExitToLobby,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_outcome_lobby"),
                            ) {
                                Text("RETURN TO LOBBY", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}
