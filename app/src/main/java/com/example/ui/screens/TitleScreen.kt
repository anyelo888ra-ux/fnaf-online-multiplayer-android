package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.FacilityNights
import com.example.network.ConnectionStatus
import com.example.network.UserSettings
import com.example.ui.components.CrtOverlay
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
fun TitleScreen(
    settings: UserSettings,
    connectionStatus: ConnectionStatus,
    showSafetyNotice: Boolean,
    onDismissSafetyNotice: () -> Unit,
    onOpenLobby: () -> Unit,
    onStartSoloShift: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCredits: () -> Unit,
) {
    var showHowToPlay by remember { mutableStateOf(false) }
    var showStatsModal by remember { mutableStateOf(false) }
    var manualPage by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBlack),
    ) {
        Image(
            painter = painterResource(R.drawable.img_security_office_1797276706828),
            contentDescription = "Fazbear Security Office backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.45f),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            AbyssBlack.copy(alpha = 0.94f),
                            AbyssBlack.copy(alpha = 0.65f),
                            AbyssBlack.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

        CrtOverlay(
            staticIntensity = 0.09f,
            disableStatic = settings.removeStatic,
            disableFlashing = settings.removeFlashing,
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Branding, 7-Night Stars & Disclaimer
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = CrimsonAlert.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CrimsonAlert),
                    ) {
                        Text(
                            text = "UNOFFICIAL OPEN-SOURCE ANDROID PORT",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonAlert,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    Text(
                        text = "FNAF ONLINE\nMULTIPLAYER",
                        style = MaterialTheme.typography.displayLarge,
                        color = GhostWhite,
                    )

                    Text(
                        text = "Original PC Game by BrianMPZ • 7-Night Cross-Play • Operator: ${settings.callsign}",
                        style = MaterialTheme.typography.titleMedium,
                        color = DimSilver,
                    )

                    // 7-Night Star Progress Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val badgeColor = when (connectionStatus) {
                            ConnectionStatus.CONNECTED -> PhosphorGreen
                            ConnectionStatus.CONNECTING, ConnectionStatus.RECONNECTING -> AmberPower
                            ConnectionStatus.ERROR -> CrimsonAlert
                            ConnectionStatus.DISCONNECTED -> DimSilver
                        }
                        Surface(
                            color = MonitorSlate.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSteel),
                        ) {
                            Text(
                                text = "NET: ${connectionStatus.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }

                        Surface(
                            color = MonitorSlate.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSteel),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text("NIGHTS:", style = MaterialTheme.typography.labelSmall, color = AmberPower)
                                Spacer(Modifier.width(4.dp))
                                (1..7).forEach { night ->
                                    val done = settings.isNightCompleted(night)
                                    Icon(
                                        imageVector = if (done) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = "Night $night ${if (done) "completed" else "incomplete"}",
                                        tint = if (done) AmberPower else DimSilver.copy(alpha = 0.45f),
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    color = MonitorSlate.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Disclaimer",
                            tint = AmberPower,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.disclaimer_banner),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DimSilver,
                        )
                    }
                }
            }

            // Right: Shift Terminal Menu
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxWidth()
                    .background(MonitorSlate.copy(alpha = 0.82f), RoundedCornerShape(12.dp))
                    .border(1.dp, BorderSteel, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "SHIFT TERMINAL • NIGHTS 1–7",
                    style = MaterialTheme.typography.labelLarge,
                    color = PhosphorGreen,
                )

                Button(
                    onClick = onOpenLobby,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert,
                        contentColor = GhostWhite,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("btn_title_crossplay_lobby"),
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = "Cross-Play Lobby")
                    Spacer(Modifier.width(10.dp))
                    Text("CROSS-PLAY LOBBY", style = MaterialTheme.typography.titleLarge)
                }

                Button(
                    onClick = onStartSoloShift,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhosphorGreen,
                        contentColor = AbyssBlack,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .testTag("btn_title_solo_shift"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Start Solo Shift")
                    Spacer(Modifier.width(10.dp))
                    Text("SOLO SHIFT (OFFLINE)", style = MaterialTheme.typography.titleLarge)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { showHowToPlay = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_title_how_to_play"),
                    ) {
                        Icon(Icons.Filled.HelpOutline, contentDescription = "How To Play")
                        Spacer(Modifier.width(6.dp))
                        Text("MANUAL", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = { showStatsModal = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_title_stats"),
                    ) {
                        Icon(Icons.Filled.BarChart, contentDescription = "7-Night Progress")
                        Spacer(Modifier.width(6.dp))
                        Text("7 NIGHTS", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_title_settings"),
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                        Spacer(Modifier.width(6.dp))
                        Text("SETTINGS", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onOpenCredits,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_title_credits"),
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = "Credits and License")
                        Spacer(Modifier.width(6.dp))
                        Text("CREDITS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showSafetyNotice && !settings.removeFlashing) {
        AlertDialog(
            onDismissRequest = onDismissSafetyNotice,
            containerColor = MonitorSlate,
            titleContentColor = AmberPower,
            textContentColor = GhostWhite,
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = "Photosensitivity Warning", tint = AmberPower)
            },
            title = {
                Text("CONTENT & FLASHING WARNING", style = MaterialTheme.typography.headlineMedium)
            },
            text = {
                Text(
                    "This horror port contains CRT static, flashing lights, loud audio stingers, and jumpscares. You can disable flashing effects, static noise, and loud jumpscare sounds anytime in Accessibility Settings.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissSafetyNotice,
                    colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                    modifier = Modifier.testTag("btn_safety_continue"),
                ) {
                    Text("UNDERSTOOD")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onDismissSafetyNotice()
                        onOpenSettings()
                    },
                    modifier = Modifier.testTag("btn_safety_accessibility"),
                ) {
                    Text("ACCESSIBILITY")
                }
            },
        )
    }

    if (showHowToPlay) {
        val pages = listOf(
            "1/5 • SECURITY OFFICE" to "Watch CAM 1A–7 on the tablet (Night Vision works even at low power). Seal Left/Right doors when threats reach 2B/4B, wind Freddy's Music Box on Night 2+, flash Foxy, and type 4-digit Security Codes before the timer hits 0.",
            "2/5 • PARTS & SERVICE" to "Manage reserve batteries and room heat (<120°C). Transfer +10% Reserve Power to the facility grid whenever Security runs low, vent heat to prevent thermal lockouts, and solve the 5-letter terminal cipher to recharge reserves.",
            "3/5 • BACKSTAGE" to "Keep facility relays online (Reboot System) and crank the auxiliary generator (+7% Power). On Night 3+, watch Prototype Endo-01 creeping toward the floor X marker and Shock it before proximity reaches 100%.",
            "4/5 • JANITOR'S CLOSET" to "Monitor closet threats with the Motion Sensor and Audio Lure. Pull down the Golden Freddy Mask when exposure rises, but watch Suit Oxygen—reopen the mask and replenish O2 before suffocating.",
            "5/5 • PURPLE GUY & SPECTATE" to "In Purple Guy Mode, spend Purple Orbs earned each hour to Jam CCTV feeds, inject Security Code popups, or Surge animatronics toward the office. Spectators can watch feeds and coordinate voice comms hazard-free.",
        )
        val (pageTitle, pageBody) = pages[manualPage]
        AlertDialog(
            onDismissRequest = { showHowToPlay = false },
            containerColor = MonitorSlate,
            titleContentColor = PhosphorGreen,
            textContentColor = GhostWhite,
            title = { Text(pageTitle, style = MaterialTheme.typography.headlineMedium) },
            text = { Text(pageBody, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                Button(
                    onClick = {
                        if (manualPage < pages.lastIndex) manualPage++ else showHowToPlay = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                ) {
                    Text(if (manualPage < pages.lastIndex) "NEXT PAGE" else "CLOSE MANUAL")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        if (manualPage > 0) manualPage-- else showHowToPlay = false
                    },
                ) {
                    Text(if (manualPage > 0) "PREVIOUS" else "DISMISS")
                }
            },
        )
    }

    if (showStatsModal) {
        AlertDialog(
            onDismissRequest = { showStatsModal = false },
            containerColor = MonitorSlate,
            titleContentColor = AmberPower,
            textContentColor = GhostWhite,
            title = { Text("7-NIGHT SHIFT TRACKER", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Shifts Played: ${settings.matchesPlayed} • Survived (6 AM): ${settings.matchesWon} • Unlocked Up To: Night ${settings.highestUnlockedNight}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DimSilver,
                    )
                    Spacer(Modifier.height(4.dp))
                    FacilityNights.all.forEach { spec ->
                        val completed = settings.isNightCompleted(spec.nightNumber)
                        val unlocked = settings.isNightSelectable(spec.nightNumber)
                        Surface(
                            color = PanelSteel,
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                when {
                                    completed -> PhosphorGreen
                                    spec.isOvertimeNight -> CrimsonAlert
                                    else -> BorderSteel
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = spec.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (spec.isOvertimeNight) CrimsonAlert else GhostWhite,
                                    )
                                    Text(
                                        text = when {
                                            completed -> "SURVIVED ★"
                                            unlocked -> "UNLOCKED"
                                            else -> "LOCKED"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            completed -> PhosphorGreen
                                            unlocked -> AmberPower
                                            else -> DimSilver
                                        },
                                    )
                                }
                                Text(spec.summary, style = MaterialTheme.typography.bodyMedium, color = DimSilver)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showStatsModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                ) {
                    Text("CLOSE")
                }
            },
        )
    }
}
