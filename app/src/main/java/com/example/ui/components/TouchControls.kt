package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DoorSliding
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.audio.VoiceCommsState
import com.example.game.GameSessionState
import com.example.network.RoleType
import com.example.permissions.MicPermissionState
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
import kotlin.math.hypot

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    size: Dp = 124.dp,
    onVectorChange: (dx: Float, dy: Float) -> Unit,
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                val radiusPx = this.size.width / 2f
                val maxKnobTravel = radiusPx * 0.62f
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onVectorChange(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onVectorChange(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val raw = knobOffset + dragAmount
                        val dist = hypot(raw.x, raw.y)
                        val clamped = if (dist > maxKnobTravel && dist > 0f) {
                            Offset(raw.x / dist * maxKnobTravel, raw.y / dist * maxKnobTravel)
                        } else {
                            raw
                        }
                        knobOffset = clamped
                        val normX = (clamped.x / maxKnobTravel).let { if (kotlin.math.abs(it) < 0.1f) 0f else it }
                        val normY = (clamped.y / maxKnobTravel).let { if (kotlin.math.abs(it) < 0.1f) 0f else it }
                        onVectorChange(normX, normY)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerRadius = this.size.minDimension / 2f - 4.dp.toPx()

            drawCircle(
                color = MonitorSlate.copy(alpha = 0.68f),
                radius = outerRadius,
                center = center,
            )
            drawCircle(
                color = BorderSteel.copy(alpha = 0.85f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
            drawLine(
                color = DimSilver.copy(alpha = 0.25f),
                start = Offset(center.x - outerRadius * 0.7f, center.y),
                end = Offset(center.x + outerRadius * 0.7f, center.y),
                strokeWidth = 1.dp.toPx(),
            )
            drawLine(
                color = DimSilver.copy(alpha = 0.25f),
                start = Offset(center.x, center.y - outerRadius * 0.7f),
                end = Offset(center.x, center.y + outerRadius * 0.7f),
                strokeWidth = 1.dp.toPx(),
            )

            val knobPos = center + knobOffset
            drawCircle(
                color = GhostWhite.copy(alpha = 0.24f),
                radius = outerRadius * 0.38f,
                center = knobPos,
            )
            drawCircle(
                color = CrimsonAlert.copy(alpha = 0.8f),
                radius = outerRadius * 0.38f,
                center = knobPos,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}

@Composable
fun TacticalActionPad(
    role: RoleType,
    gameState: GameSessionState,
    hudScale: Float,
    onToggleLeftDoor: () -> Unit,
    onToggleRightDoor: () -> Unit,
    onToggleLeftLight: () -> Unit,
    onToggleRightLight: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onToggleCamera: () -> Unit,
    onRoleInteract: () -> Unit,
    onWindMusicBox: () -> Unit,
    onVentHeat: () -> Unit,
    onOpenCipherModal: () -> Unit,
    onShockEndo: () -> Unit,
    onRebootSystem: () -> Unit,
    onToggleMask: () -> Unit,
    onToggleMotionSensor: () -> Unit,
    onPurpleGuyAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val btnHeight = (48 * hudScale).dp
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        when (role) {
            RoleType.SECURITY_GUARD -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudActionButton(
                        label = if (gameState.leftDoorClosed) "L SHUT" else "L DOOR",
                        icon = Icons.Filled.DoorSliding,
                        active = gameState.leftDoorClosed,
                        activeColor = CrimsonAlert,
                        height = btnHeight,
                        testTag = "btn_left_door",
                        onClick = onToggleLeftDoor,
                    )
                    HudActionButton(
                        label = if (gameState.rightDoorClosed) "R SHUT" else "R DOOR",
                        icon = Icons.Filled.DoorSliding,
                        active = gameState.rightDoorClosed,
                        activeColor = CrimsonAlert,
                        height = btnHeight,
                        testTag = "btn_right_door",
                        onClick = onToggleRightDoor,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudActionButton(
                        label = "L LIGHT",
                        icon = Icons.Filled.Lightbulb,
                        active = gameState.leftLightOn,
                        activeColor = AmberPower,
                        height = btnHeight,
                        testTag = "btn_left_light",
                        onClick = onToggleLeftLight,
                    )
                    HudActionButton(
                        label = "R LIGHT",
                        icon = Icons.Filled.Lightbulb,
                        active = gameState.rightLightOn,
                        activeColor = AmberPower,
                        height = btnHeight,
                        testTag = "btn_right_light",
                        onClick = onToggleRightLight,
                    )
                }
            }
            RoleType.PARTS_AND_SERVICE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudActionButton(
                        label = "VENT HEAT (${gameState.partsTempCelsius.toInt()}°C)",
                        icon = Icons.Filled.Thermostat,
                        active = gameState.partsOverheated,
                        activeColor = CrimsonAlert,
                        height = btnHeight,
                        testTag = "btn_vent_heat",
                        onClick = onVentHeat,
                    )
                    HudActionButton(
                        label = "CIPHER (${gameState.reservePowerPercent.toInt()}%)",
                        icon = Icons.Filled.Key,
                        active = false,
                        activeColor = AmberPower,
                        height = btnHeight,
                        testTag = "btn_open_cipher",
                        onClick = onOpenCipherModal,
                    )
                }
            }
            RoleType.BACKSTAGE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudActionButton(
                        label = "SHOCK ENDO (-${gameState.endoShockCost.toInt()}%)",
                        icon = Icons.Filled.Bolt,
                        active = gameState.endoProximity >= 0.7f,
                        activeColor = CrimsonAlert,
                        height = btnHeight,
                        testTag = "btn_shock_endo",
                        onClick = onShockEndo,
                    )
                    HudActionButton(
                        label = "REBOOT (${gameState.systemsOfflineCount})",
                        icon = Icons.Filled.Refresh,
                        active = gameState.systemsOfflineCount > 0,
                        activeColor = AmberPower,
                        height = btnHeight,
                        testTag = "btn_reboot_system",
                        onClick = onRebootSystem,
                    )
                }
            }
            RoleType.JANITOR -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudActionButton(
                        label = if (gameState.janitorMaskClosed) "OPEN MASK" else "CLOSE MASK",
                        icon = Icons.Filled.Masks,
                        active = gameState.janitorMaskClosed,
                        activeColor = AmberPower,
                        height = btnHeight,
                        testTag = "btn_janitor_mask",
                        onClick = onToggleMask,
                    )
                    HudActionButton(
                        label = if (gameState.janitorMotionSensorOn) "SENSOR ON" else "SENSOR OFF",
                        icon = Icons.Filled.Sensors,
                        active = gameState.janitorMotionSensorOn,
                        activeColor = PhosphorGreen,
                        height = btnHeight,
                        testTag = "btn_janitor_sensor",
                        onClick = onToggleMotionSensor,
                    )
                }
            }
            RoleType.PURPLE_GUY -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudActionButton(
                        label = "JAM CAMS",
                        icon = Icons.Filled.Warning,
                        active = false,
                        activeColor = PurpleGuyViolet,
                        height = btnHeight,
                        testTag = "btn_pg_jam",
                        onClick = { onPurpleGuyAction("JAM") },
                    )
                    HudActionButton(
                        label = "SEND CODE",
                        icon = Icons.Filled.Key,
                        active = false,
                        activeColor = PurpleGuyViolet,
                        height = btnHeight,
                        testTag = "btn_pg_code",
                        onClick = { onPurpleGuyAction("CODE") },
                    )
                }
            }
            RoleType.SPECTATOR -> Unit
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (role != RoleType.SPECTATOR) {
                HudActionButton(
                    label = if (gameState.localPlayer.flashlightOn) "TORCH ON" else "FLASHLIGHT",
                    icon = Icons.Filled.FlashlightOn,
                    active = gameState.localPlayer.flashlightOn,
                    activeColor = AmberPower,
                    height = btnHeight,
                    testTag = "btn_flashlight",
                    onClick = onToggleFlashlight,
                )
            }
            HudActionButton(
                label = if (gameState.cameraTabletOpen) "CLOSE CAM" else "CAMERAS",
                icon = Icons.Filled.Videocam,
                active = gameState.cameraTabletOpen,
                activeColor = PhosphorGreen,
                height = btnHeight,
                testTag = "btn_toggle_cameras",
                onClick = onToggleCamera,
            )
        }

        val (interactLabel, interactIcon, interactColor) = when (role) {
            RoleType.SECURITY_GUARD -> Triple("WIND BOX (${gameState.musicBoxPercent.toInt()}%)", Icons.Filled.MusicNote, AmberPower)
            RoleType.PARTS_AND_SERVICE -> Triple("ROUTE +10% PWR", Icons.Filled.Bolt, PhosphorGreen)
            RoleType.BACKSTAGE -> Triple("CRANK GEN (+7%)", Icons.Filled.Build, PhosphorGreen)
            RoleType.JANITOR -> Triple("REPLENISH O2 (${gameState.janitorOxygen.toInt()}%)", Icons.Filled.Air, PhosphorGreen)
            RoleType.PURPLE_GUY -> Triple("SURGE (${gameState.purpleOrbs} ORBS)", Icons.Filled.Warning, PurpleGuyViolet)
            RoleType.SPECTATOR -> Triple("LOG OBSERVATION", Icons.Filled.Visibility, AmberPower)
        }

        HudActionButton(
            label = interactLabel,
            icon = interactIcon,
            active = role == RoleType.SECURITY_GUARD && gameState.musicBoxPercent < 35f,
            activeColor = interactColor,
            height = btnHeight,
            testTag = "btn_role_interact",
            onClick = if (role == RoleType.SECURITY_GUARD) onWindMusicBox else onRoleInteract,
        )
    }
}

@Composable
private fun HudActionButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    height: Dp,
    testTag: String,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (active) activeColor.copy(alpha = 0.88f) else MonitorSlate.copy(alpha = 0.85f),
        label = "hud_btn_bg",
    )
    val contentColor = if ((active && activeColor == AmberPower) || (active && activeColor == PhosphorGreen)) {
        AbyssBlack
    } else {
        GhostWhite
    }

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            contentColor = contentColor,
        ),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = height)
            .border(
                width = 1.dp,
                color = if (active) activeColor else BorderSteel,
                shape = RoundedCornerShape(8.dp),
            )
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun VoicePttHudWidget(
    voiceState: VoiceCommsState,
    micPermissionState: MicPermissionState,
    pushToTalkMode: Boolean,
    onStartPtt: () -> Unit,
    onStopPtt: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeakerphone: () -> Unit,
    onRequestMicPermission: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isGranted = micPermissionState == MicPermissionState.GRANTED
    val active = voiceState.isCapturing

    Surface(
        modifier = modifier,
        color = MonitorSlate.copy(alpha = 0.88f),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (active) PhosphorGreen else BorderSteel,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!isGranted) {
                Button(
                    onClick = onRequestMicPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_enable_mic_hud"),
                ) {
                    Icon(Icons.Filled.MicOff, contentDescription = "Microphone disabled")
                    Spacer(Modifier.width(6.dp))
                    Text("ENABLE MIC", style = MaterialTheme.typography.labelLarge)
                }
            } else if (pushToTalkMode) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 120.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) PhosphorGreen else PanelSteel)
                        .border(1.dp, if (active) PhosphorGreen else BorderSteel, RoundedCornerShape(8.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    onStartPtt()
                                    tryAwaitRelease()
                                    onStopPtt()
                                },
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("btn_ptt_hold"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (active) Icons.Filled.Mic else Icons.Filled.MicOff,
                            contentDescription = "Hold to talk",
                            tint = if (active) AbyssBlack else GhostWhite,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (active) "LIVE TX" else "HOLD PTT",
                            color = if (active) AbyssBlack else GhostWhite,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onToggleMute,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) PhosphorGreen else PanelSteel,
                        contentColor = if (active) AbyssBlack else GhostWhite,
                    ),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("btn_mic_toggle"),
                ) {
                    Icon(
                        imageVector = if (active) Icons.Filled.Mic else Icons.Filled.MicOff,
                        contentDescription = if (active) "Mute microphone" else "Unmute microphone",
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (active) "MIC ON" else "MUTED", style = MaterialTheme.typography.labelLarge)
                }
            }

            Column(
                modifier = Modifier.width(50.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = if (active) "TX LVL" else "MUTE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) PhosphorGreen else DimSilver,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(AbyssBlack),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = if (active) voiceState.micLevel.coerceIn(0.08f, 1f) else 0f)
                            .height(8.dp)
                            .background(if (voiceState.micLevel > 0.75f) AmberPower else PhosphorGreen),
                    )
                }
            }

            IconButton(
                onClick = onToggleSpeakerphone,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_speaker_route"),
            ) {
                Icon(
                    imageVector = if (voiceState.isSpeakerphone) {
                        Icons.AutoMirrored.Filled.VolumeUp
                    } else {
                        Icons.Filled.PhoneInTalk
                    },
                    contentDescription = if (voiceState.isSpeakerphone) "Speakerphone active" else "Earpiece active",
                    tint = if (voiceState.isSpeakerphone) PhosphorGreen else DimSilver,
                )
            }
        }
    }
}
