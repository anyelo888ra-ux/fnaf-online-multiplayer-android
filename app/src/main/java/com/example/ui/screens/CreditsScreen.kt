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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
fun CreditsScreen(
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    val uriHandler = LocalUriHandler.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AbyssBlack),
    ) {
        CrtOverlay(staticIntensity = 0.05f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_credits_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GhostWhite,
                    )
                }
                Text(
                    text = "CREDITS, DISCLAIMER & MIT LICENSE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GhostWhite,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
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
                        text = "UNOFFICIAL OPEN-SOURCE FAN PORT",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrimsonAlert,
                    )
                    Text(
                        text = "This Android application is an unofficial, community-driven open-source port of \"FNAF Online Multiplayer\" originally created by BrianMPZ. It is built in Kotlin and Jetpack Compose for cross-play compatibility, mobile touch controls, and GitHub Releases distribution.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = GhostWhite,
                    )
                    Text(
                        text = "Original PC Releases by BrianMPZ:",
                        style = MaterialTheme.typography.labelLarge,
                        color = PhosphorGreen,
                    )

                    LinkButton(
                        label = "Game Jolt — FNAF Online Page",
                        testTag = "link_gamejolt_page",
                        onClick = { uriHandler.openUri("https://gamejolt.com/games/fnaf-online/963459") },
                    )
                    LinkButton(
                        label = "Game Jolt — Original PC Build Download",
                        testTag = "link_gamejolt_build",
                        onClick = { uriHandler.openUri("https://gamejolt.com/get/build?game=963459&build=2100494") },
                    )
                    LinkButton(
                        label = "itch.io — BrianMPZ FNAF Online",
                        testTag = "link_itchio_page",
                        onClick = { uriHandler.openUri("https://brian-mpz.itch.io/fnaf-online") },
                    )
                }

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
                        text = "OPEN-SOURCE LICENSE (MIT)",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberPower,
                    )
                    Text(
                        text = "Source code for this Android client is released under the MIT License. Five Nights at Freddy's franchise concepts belong to Scott Cawthon; FNAF Online Multiplayer design and PC releases belong to BrianMPZ.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DimSilver,
                    )
                    Text(
                        text = "7-NIGHT ROLE QUICK-GUIDE",
                        style = MaterialTheme.typography.labelLarge,
                        color = PhosphorGreen,
                    )
                    Text(
                        text = "• Security Office: Monitor CCTV 1A–7 (with Night Vision), seal L/R doors, wind Freddy's Music Box, verify Security Codes.\n• Parts & Service: Route Reserve Power to the grid, manage heat (<120°C), and solve terminal ciphers.\n• Backstage: Crank auxiliary generators, reboot offline nodes, and shock Prototype Endo-01 at the X marker.\n• Janitor's Closet: Manage suit oxygen, pull Golden Freddy mask against exposure, deploy Audio Lures & Motion Sensors.\n• Purple Guy: Spend Purple Orbs to jam cameras, inject Security Codes, and surge animatronics.\n• Spectator: Watch facility feeds hazard-free and coordinate team voice callouts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GhostWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkButton(
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = label,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}
