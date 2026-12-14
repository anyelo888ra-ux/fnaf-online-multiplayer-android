package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.permissions.MicPermissionState
import com.example.ui.theme.AbyssBlack
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DimSilver
import com.example.ui.theme.GhostWhite
import com.example.ui.theme.MonitorSlate
import com.example.ui.theme.PhosphorGreen
import kotlin.random.Random

@Composable
fun CrtOverlay(
    modifier: Modifier = Modifier,
    staticIntensity: Float = 0.08f,
    isJammed: Boolean = false,
    disableStatic: Boolean = false,
    disableFlashing: Boolean = false,
) {
    val transition = rememberInfiniteTransition(label = "crt_flicker")
    val flickerSeed by transition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (disableFlashing) 4000 else 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "scan_seed",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val step = 6.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.Black.copy(alpha = if (disableStatic) 0.12f else 0.22f),
                topLeft = Offset(0f, y),
                size = Size(size.width, step * 0.45f),
            )
            y += step
        }

        if (!disableStatic) {
            val noiseCount = if (isJammed) 180 else (staticIntensity * 260).toInt().coerceIn(8, 90)
            val rng = Random(if (disableFlashing) 42 else flickerSeed.toInt())
            repeat(noiseCount) {
                val nx = rng.nextFloat() * size.width
                val ny = rng.nextFloat() * size.height
                val nw = (8f + rng.nextFloat() * 44f)
                val nh = if (isJammed) 4f else 2f
                val alpha = if (isJammed) 0.45f else staticIntensity
                drawRect(
                    color = GhostWhite.copy(alpha = alpha * rng.nextFloat()),
                    topLeft = Offset(nx, ny),
                    size = Size(nw, nh),
                )
            }
        }

        // Vignette edge darkening
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    AbyssBlack.copy(alpha = 0.72f),
                ),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.maxDimension * 0.65f,
            ),
            size = size,
        )
    }
}

@Composable
fun MicPermissionDialog(
    permissionState: MicPermissionState,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isPermanentlyDenied = permissionState == MicPermissionState.PERMANENTLY_DENIED

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MonitorSlate,
        titleContentColor = GhostWhite,
        textContentColor = DimSilver,
        icon = {
            Icon(
                imageVector = if (isPermanentlyDenied) Icons.Filled.MicOff else Icons.Filled.Mic,
                contentDescription = "Microphone status icon",
                tint = if (isPermanentlyDenied) CrimsonAlert else PhosphorGreen,
                modifier = Modifier.size(32.dp),
            )
        },
        title = {
            Text(
                text = stringResource(R.string.mic_permission_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isPermanentlyDenied) {
                        stringResource(R.string.mic_permission_denied)
                    } else {
                        stringResource(R.string.mic_permission_rationale)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        },
        confirmButton = {
            if (isPermanentlyDenied) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    modifier = Modifier.testTag("mic_open_settings_button"),
                ) {
                    Text(stringResource(R.string.btn_open_settings))
                }
            } else {
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = AbyssBlack),
                    modifier = Modifier.testTag("mic_grant_button"),
                ) {
                    Text(stringResource(R.string.btn_grant_mic))
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("mic_continue_muted_button"),
            ) {
                Text(stringResource(R.string.btn_continue_muted))
            }
        },
    )
}
