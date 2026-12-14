package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.FacilityNights
import com.example.game.GameSessionState
import com.example.network.ConnectionStatus
import com.example.network.GameMode
import com.example.network.LobbyLanguage
import com.example.network.PlatformType
import com.example.network.RoleType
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
fun LobbyScreen(
    gameState: GameSessionState,
    settings: UserSettings,
    connectionStatus: ConnectionStatus,
    connectionError: String?,
    latencyMs: Int,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateRoomAndConnect: (callsign: String, serverUrl: String, roomCode: String, createRoom: Boolean) -> Unit,
    onDisconnect: () -> Unit,
    onSetLobbyVisibility: (isPublic: Boolean, password: String) -> Unit,
    onSelectLanguage: (LobbyLanguage) -> Unit,
    onToggleShuffleRoles: () -> Unit,
    onSetPurpleGuyStrength: (Int) -> Unit,
    onSendLobbyChat: (String) -> Unit,
    onSelectRole: (RoleType) -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onSelectNight: (Int) -> Unit,
    onToggleReady: () -> Unit,
    onStartMatch: () -> Unit,
    onStartSoloPractice: () -> Unit,
) {
    BackHandler { onBack() }

    var roomCodeInput by remember(gameState.roomCode) { mutableStateOf(gameState.roomCode) }
    var serverUrlInput by remember(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var callsignInput by remember(settings.callsign) { mutableStateOf(settings.callsign) }
    var passwordInput by remember(gameState.lobbyPassword) { mutableStateOf(gameState.lobbyPassword) }
    var chatInput by remember { mutableStateOf("") }

    val selectedRole = RoleType.entries.firstOrNull { it.name == gameState.localPlayer.role }
        ?: RoleType.SECURITY_GUARD

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBlack),
    ) {
        CrtOverlay(
            staticIntensity = 0.05f,
            disableStatic = settings.removeStatic,
            disableFlashing = settings.removeFlashing,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top Header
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
                            .testTag("btn_lobby_back"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Title",
                            tint = GhostWhite,
                        )
                    }
                    Column {
                        Text(
                            text = "CROSS-PLAY MULTIPLAYER LOBBY",
                            style = MaterialTheme.typography.headlineMedium,
                            color = GhostWhite,
                        )
                        Text(
                            text = "PC & Android Shared Rooms • Public/Private • Nights 1–7",
                            style = MaterialTheme.typography.labelSmall,
                            color = DimSilver,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val statusColor = when (connectionStatus) {
                        ConnectionStatus.CONNECTED -> PhosphorGreen
                        ConnectionStatus.CONNECTING, ConnectionStatus.RECONNECTING -> AmberPower
                        ConnectionStatus.ERROR -> CrimsonAlert
                        ConnectionStatus.DISCONNECTED -> DimSilver
                    }
                    Surface(
                        color = MonitorSlate,
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor),
                    ) {
                        Text(
                            text = if (connectionStatus == ConnectionStatus.CONNECTED) {
                                "ONLINE • ${latencyMs}ms"
                            } else {
                                connectionStatus.label.uppercase()
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_lobby_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Server Settings",
                            tint = GhostWhite,
                        )
                    }
                }
            }

            // Main 2-column Lobby Body
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Column 1: Server Endpoint, Public/Private, Mode, 7-Night Selector, Roster & Chat
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .background(MonitorSlate, RoundedCornerShape(10.dp))
                        .border(1.dp, BorderSteel, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "SERVER, ROOM & VISIBILITY",
                        style = MaterialTheme.typography.labelLarge,
                        color = PhosphorGreen,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = callsignInput,
                            onValueChange = { callsignInput = it },
                            label = { Text("Callsign") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_callsign"),
                        )
                        OutlinedTextField(
                            value = roomCodeInput,
                            onValueChange = { roomCodeInput = it.uppercase().take(8) },
                            label = { Text("Room Code") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("input_room_code"),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = gameState.isPublicLobby,
                            onClick = { onSetLobbyVisibility(true, "") },
                            leadingIcon = { Icon(Icons.Filled.Public, contentDescription = "Public", modifier = Modifier.size(16.dp)) },
                            label = { Text("PUBLIC LOBBY") },
                            modifier = Modifier.testTag("chip_public_lobby"),
                        )
                        FilterChip(
                            selected = !gameState.isPublicLobby,
                            onClick = { onSetLobbyVisibility(false, passwordInput) },
                            leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "Private", modifier = Modifier.size(16.dp)) },
                            label = { Text("PRIVATE") },
                            modifier = Modifier.testTag("chip_private_lobby"),
                        )
                    }

                    if (!gameState.isPublicLobby) {
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it.take(16)
                                onSetLobbyVisibility(false, passwordInput)
                            },
                            label = { Text("Private Room Password") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_lobby_password"),
                        )
                    }

                    OutlinedTextField(
                        value = serverUrlInput,
                        onValueChange = { serverUrlInput = it },
                        label = { Text("WebSocket Server Endpoint (PC/Relay)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_server_url"),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onUpdateRoomAndConnect(callsignInput, serverUrlInput, roomCodeInput, false)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_join_room"),
                        ) {
                            Icon(Icons.Filled.Link, contentDescription = "Join Room", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("JOIN", style = MaterialTheme.typography.labelLarge)
                        }

                        OutlinedButton(
                            onClick = {
                                onUpdateRoomAndConnect(callsignInput, serverUrlInput, roomCodeInput, true)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_create_room"),
                        ) {
                            Text(if (gameState.isPublicLobby) "HOST PUBLIC" else "HOST PRIVATE", style = MaterialTheme.typography.labelLarge)
                        }

                        if (connectionStatus != ConnectionStatus.DISCONNECTED) {
                            OutlinedButton(
                                onClick = onDisconnect,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_disconnect"),
                            ) {
                                Text("DROP", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    if (!connectionError.isNullOrBlank()) {
                        Text(
                            text = "Error: $connectionError",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrimsonAlert,
                        )
                    }

                    // Lobby Language Pills (ENG/SPA/POR/RUS/FRA/POL/DEU/JPN/CHN)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("LANG:", style = MaterialTheme.typography.labelSmall, color = DimSilver)
                        LobbyLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = gameState.lobbyLanguage == lang,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.code, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("chip_lang_${lang.code.lowercase()}"),
                            )
                        }
                    }

                    // Mode & 7-Night Selector
                    Text(
                        text = "GAME MODE & NIGHT (1–7)",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberPower,
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        GameMode.entries.forEach { mode ->
                            FilterChip(
                                selected = gameState.mode == mode,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.displayName, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("chip_mode_${mode.name.lowercase()}"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FacilityNights.all.forEach { spec ->
                            val selectable = settings.isNightSelectable(spec.nightNumber)
                            FilterChip(
                                selected = gameState.nightNumber == spec.nightNumber,
                                enabled = selectable,
                                onClick = { onSelectNight(spec.nightNumber) },
                                label = {
                                    Text(
                                        text = if (selectable) spec.badgeLabel else "${spec.badgeLabel} 🔒",
                                        color = if (spec.isOvertimeNight && selectable) CrimsonAlert else GhostWhite,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                modifier = Modifier.testTag("chip_night_${spec.nightNumber}"),
                            )
                        }
                    }

                    val activeNightSpec = FacilityNights.specFor(gameState.nightNumber)
                    Text(
                        text = "${activeNightSpec.title}: ${activeNightSpec.summary}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (activeNightSpec.isOvertimeNight) CrimsonAlert else DimSilver,
                    )

                    if (gameState.mode == GameMode.PURPLE_GUY_MODE) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "PG STRENGTH: ${gameState.purpleGuyStrength}/7",
                                style = MaterialTheme.typography.labelSmall,
                                color = PurpleGuyViolet,
                            )
                            Slider(
                                value = gameState.purpleGuyStrength.toFloat(),
                                onValueChange = { onSetPurpleGuyStrength(it.toInt()) },
                                valueRange = 1f..7f,
                                steps = 5,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Cross-play Roster
                    Text(
                        text = "ROSTER (${1 + gameState.teammates.size}/5) • ROOM ${gameState.roomCode}",
                        style = MaterialTheme.typography.labelLarge,
                        color = PhosphorGreen,
                    )

                    val roster = listOf(gameState.localPlayer) + gameState.teammates
                    roster.forEach { player ->
                        val isPc = player.platform != PlatformType.ANDROID.name
                        Surface(
                            color = PanelSteel,
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (player.isReady) PhosphorGreen else BorderSteel,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isPc) Icons.Filled.Computer else Icons.Filled.PhoneAndroid,
                                        contentDescription = player.platform,
                                        tint = if (isPc) AmberPower else PhosphorGreen,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "${player.callsign} (${player.role})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GhostWhite,
                                        )
                                        Text(
                                            text = "${player.platform} • ${if (player.isHost) "HOST" else "CLIENT"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DimSilver,
                                        )
                                    }
                                }

                                if (player.isReady) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Ready",
                                        tint = PhosphorGreen,
                                    )
                                }
                            }
                        }
                    }

                    // Compact In-Lobby Chat
                    Text("LOBBY CHAT", style = MaterialTheme.typography.labelLarge, color = AmberPower)
                    if (gameState.lobbyChat.isEmpty()) {
                        Text("No messages yet. Coordinate roles or room codes here.", style = MaterialTheme.typography.bodyMedium, color = DimSilver)
                    } else {
                        gameState.lobbyChat.takeLast(4).forEach { msg ->
                            Text(
                                text = "${msg.sender}: ${msg.text}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GhostWhite,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            label = { Text("Send chat...") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_lobby_chat"),
                        )
                        IconButton(
                            onClick = {
                                onSendLobbyChat(chatInput)
                                chatInput = ""
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_send_lobby_chat"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Chat", tint = PhosphorGreen)
                        }
                    }
                }

                // Column 2: Role Selector (+ Spectator + Shuffle) & Launch Actions
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .background(MonitorSlate, RoundedCornerShape(10.dp))
                        .border(1.dp, BorderSteel, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "SELECT ROLE",
                            style = MaterialTheme.typography.labelLarge,
                            color = PhosphorGreen,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Shuffle, contentDescription = "Shuffle Roles", tint = AmberPower, modifier = Modifier.size(16.dp))
                            Text("SHUFFLE", style = MaterialTheme.typography.labelSmall, color = DimSilver)
                            Switch(
                                checked = gameState.shuffleRoles,
                                onCheckedChange = { onToggleShuffleRoles() },
                                modifier = Modifier.testTag("switch_shuffle_roles"),
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(RoleType.entries) { role ->
                            val isSelected = role == selectedRole
                            val accent = when (role) {
                                RoleType.PURPLE_GUY -> PurpleGuyViolet
                                RoleType.SPECTATOR -> AmberPower
                                else -> CrimsonAlert
                            }
                            Surface(
                                color = if (isSelected) accent.copy(alpha = 0.22f) else PanelSteel,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) accent else BorderSteel,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectRole(role) }
                                    .testTag("role_card_${role.name.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = role.displayName.uppercase(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (isSelected) GhostWhite else DimSilver,
                                        )
                                        Text(
                                            text = role.roomTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (role == RoleType.PURPLE_GUY) PurpleGuyViolet else AmberPower,
                                        )
                                    }
                                    Text(
                                        text = role.objectiveSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DimSilver,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onToggleReady,
                            modifier = Modifier
                                .weight(0.75f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_toggle_ready"),
                        ) {
                            Text(
                                text = if (gameState.localPlayer.isReady) "READY ✓" else "SET READY",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (gameState.localPlayer.isReady) PhosphorGreen else GhostWhite,
                            )
                        }

                        Button(
                            onClick = {
                                if (connectionStatus == ConnectionStatus.CONNECTED) {
                                    onStartMatch()
                                } else {
                                    onStartSoloPractice()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (connectionStatus == ConnectionStatus.CONNECTED) {
                                    CrimsonAlert
                                } else {
                                    PhosphorGreen
                                },
                                contentColor = if (connectionStatus == ConnectionStatus.CONNECTED) {
                                    GhostWhite
                                } else {
                                    AbyssBlack
                                },
                            ),
                            modifier = Modifier
                                .weight(1.25f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_launch_shift"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Launch Shift")
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (connectionStatus == ConnectionStatus.CONNECTED) {
                                    "START NIGHT ${gameState.nightNumber}"
                                } else {
                                    "SOLO NIGHT ${gameState.nightNumber}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
