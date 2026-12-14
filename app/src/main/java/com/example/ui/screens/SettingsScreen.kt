package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.network.DefaultServerPresets
import com.example.network.UserSettings
import com.example.permissions.MicPermissionState
import com.example.ui.components.CrtOverlay
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.AmberPower
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DimSilver
import com.example.ui.theme.GhostWhite
import com.example.ui.theme.MonitorSlate
import com.example.ui.theme.PhosphorGreen

@Composable
fun SettingsScreen(
    settings: UserSettings,
    micPermissionState: MicPermissionState,
    onBack: () -> Unit,
    onSaveConnection: (callsign: String, serverUrl: String, roomCode: String) -> Unit,
    onSaveAudioAndControls: (ptt: Boolean, speaker: Boolean, haptics: Boolean, hudScale: Float) -> Unit,
    onSaveAccessibilityAndProgression: (
        removeFlashing: Boolean,
        removeStatic: Boolean,
        calmJumpscare: Boolean,
        disableVoiceSfx: Boolean,
        unlockAllNights: Boolean,
    ) -> Unit,
    onRequestMicPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
) {
    BackHandler { onBack() }

    var callsign by remember(settings.callsign) { mutableStateOf(settings.callsign) }
    var serverUrl by remember(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var roomCode by remember(settings.lastRoomCode) { mutableStateOf(settings.lastRoomCode) }
    var pushToTalk by remember(settings.pushToTalkEnabled) { mutableStateOf(settings.pushToTalkEnabled) }
    var speakerphone by remember(settings.speakerphoneEnabled) { mutableStateOf(settings.speakerphoneEnabled) }
    var haptics by remember(settings.hapticsEnabled) { mutableStateOf(settings.hapticsEnabled) }
    var hudScale by remember(settings.hudScale) { mutableFloatStateOf(settings.hudScale) }
    var removeFlashing by remember(settings.removeFlashing) { mutableStateOf(settings.removeFlashing) }
    var removeStatic by remember(settings.removeStatic) { mutableStateOf(settings.removeStatic) }
    var calmJumpscare by remember(settings.calmJumpscareAudio) { mutableStateOf(settings.calmJumpscareAudio) }
    var disableVoiceSfx by remember(settings.disableVoiceSfx) { mutableStateOf(settings.disableVoiceSfx) }
    var unlockAllNights by remember(settings.unlockAllNights) { mutableStateOf(settings.unlockAllNights) }
    var savedBanner by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBlack),
    ) {
        CrtOverlay(
            staticIntensity = 0.05f,
            disableStatic = removeStatic,
            disableFlashing = removeFlashing,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_settings_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = GhostWhite,
                        )
                    }
                    Text(
                        text = "SERVER, ACCESSIBILITY & VOICE SETTINGS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = GhostWhite,
                    )
                }

                Button(
                    onClick = {
                        onSaveConnection(callsign, serverUrl, roomCode)
                        onSaveAudioAndControls(pushToTalk, speakerphone, haptics, hudScale)
                        onSaveAccessibilityAndProgression(
                            removeFlashing,
                            removeStatic,
                            calmJumpscare,
                            disableVoiceSfx,
                            unlockAllNights,
                        )
                        savedBanner = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_save_settings"),
                ) {
                    Icon(Icons.Filled.Save, contentDescription = "Save Settings")
                    Spacer(Modifier.width(6.dp))
                    Text(if (savedBanner) "SAVED ✓" else "SAVE ALL", style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Left: Cross-Play Server Endpoints + Accessibility
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(MonitorSlate, RoundedCornerShape(10.dp))
                        .border(1.dp, BorderSteel, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "CROSS-PLAY SERVER CONFIGURATION",
                        style = MaterialTheme.typography.labelLarge,
                        color = PhosphorGreen,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DefaultServerPresets.presets.forEach { preset ->
                            FilterChip(
                                selected = serverUrl == preset.endpointUrl,
                                onClick = {
                                    serverUrl = preset.endpointUrl
                                    savedBanner = false
                                },
                                label = { Text(preset.name, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("preset_${preset.id}"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = {
                            serverUrl = it
                            savedBanner = false
                        },
                        label = { Text("WebSocket Server Endpoint") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_server_url"),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = callsign,
                            onValueChange = {
                                callsign = it
                                savedBanner = false
                            },
                            label = { Text("Operator Callsign") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = roomCode,
                            onValueChange = {
                                roomCode = it.uppercase().take(8)
                                savedBanner = false
                            },
                            label = { Text("Default Room Code") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f),
                        )
                    }

                    Text(
                        text = "ACCESSIBILITY & 7-NIGHT PROGRESSION",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberPower,
                    )
                    SettingToggleRow(
                        title = "Remove Triggering Flashing",
                        subtitle = "Suppresses strobing lights and rapid CRT flicker",
                        checked = removeFlashing,
                        testTag = "switch_remove_flashing",
                        onCheckedChange = { removeFlashing = it; savedBanner = false },
                    )
                    SettingToggleRow(
                        title = "Remove Static Effect",
                        subtitle = "Hides grainy static overlay on feeds and menus",
                        checked = removeStatic,
                        testTag = "switch_remove_static",
                        onCheckedChange = { removeStatic = it; savedBanner = false },
                    )
                    SettingToggleRow(
                        title = "Replace Jumpscare Sound",
                        subtitle = "Uses a softer chime instead of sharp stingers",
                        checked = calmJumpscare,
                        testTag = "switch_calm_jumpscare",
                        onCheckedChange = { calmJumpscare = it; savedBanner = false },
                    )
                    SettingToggleRow(
                        title = "Disable Voice Chat SFX",
                        subtitle = "Mutes ping/beep effects on incoming callouts",
                        checked = disableVoiceSfx,
                        testTag = "switch_disable_voice_sfx",
                        onCheckedChange = { disableVoiceSfx = it; savedBanner = false },
                    )
                    SettingToggleRow(
                        title = "Unlock All 7 Nights",
                        subtitle = "Allow selecting Nights 1–7 immediately without clearing prior nights",
                        checked = unlockAllNights,
                        testTag = "switch_unlock_all_nights",
                        onCheckedChange = { unlockAllNights = it; savedBanner = false },
                    )
                }

                // Right: Microphone Permission, Voice Routing & Touch Scale
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(MonitorSlate, RoundedCornerShape(10.dp))
                        .border(1.dp, BorderSteel, RoundedCornerShape(10.dp))
                        .padding(14.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "VOICE COMMS & TOUCH CONTROLS",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberPower,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (micPermissionState == MicPermissionState.GRANTED) {
                                    Icons.Filled.Mic
                                } else {
                                    Icons.Filled.MicOff
                                },
                                contentDescription = "Mic status",
                                tint = if (micPermissionState == MicPermissionState.GRANTED) {
                                    PhosphorGreen
                                } else {
                                    CrimsonAlert
                                },
                            )
                            Text(
                                text = "Mic Status: ${micPermissionState.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = GhostWhite,
                            )
                        }
                        if (micPermissionState == MicPermissionState.PERMANENTLY_DENIED) {
                            OutlinedButton(
                                onClick = onOpenAppSettings,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text("OPEN SETTINGS")
                            }
                        } else if (micPermissionState != MicPermissionState.GRANTED) {
                            Button(
                                onClick = onRequestMicPermission,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_settings_grant_mic"),
                            ) {
                                Text("GRANT MIC")
                            }
                        }
                    }

                    SettingToggleRow(
                        title = "Push-To-Talk (PTT) Mode",
                        subtitle = "Hold HUD button to transmit; disable for open-mic toggle",
                        checked = pushToTalk,
                        testTag = "switch_ptt_mode",
                        onCheckedChange = {
                            pushToTalk = it
                            savedBanner = false
                        },
                    )
                    SettingToggleRow(
                        title = "Speakerphone Routing",
                        subtitle = "Route multiplayer voice comms to device loudspeaker",
                        checked = speakerphone,
                        testTag = "switch_speakerphone",
                        onCheckedChange = {
                            speakerphone = it
                            savedBanner = false
                        },
                    )
                    SettingToggleRow(
                        title = "Tactile Haptic Feedback",
                        subtitle = "Vibrate on blast door slams, camera blips & alerts",
                        checked = haptics,
                        testTag = "switch_haptics",
                        onCheckedChange = {
                            haptics = it
                            savedBanner = false
                        },
                    )

                    Column {
                        Text(
                            text = "Touch HUD Scale: ${(hudScale * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            color = GhostWhite,
                        )
                        Slider(
                            value = hudScale,
                            onValueChange = {
                                hudScale = it
                                savedBanner = false
                            },
                            valueRange = 0.8f..1.3f,
                            modifier = Modifier.testTag("slider_hud_scale"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = GhostWhite)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = DimSilver)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
