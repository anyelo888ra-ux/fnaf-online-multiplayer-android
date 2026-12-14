package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Nightlight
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.FacilityCameras
import com.example.network.AnimatronicNetworkState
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
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun CameraTabletOverlay(
    selectedCamId: String,
    animatronics: List<AnimatronicNetworkState>,
    endoProximity: Float,
    audioLureEfficiency: Int,
    nightVisionActive: Boolean,
    isJammed: Boolean,
    disableStatic: Boolean,
    disableFlashing: Boolean,
    formattedClock: String,
    powerPercent: Float,
    onSelectCam: (String) -> Unit,
    onToggleNightVision: () -> Unit,
    onTriggerAudioLure: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeNode = FacilityCameras.all.firstOrNull { it.id == selectedCamId } ?: FacilityCameras.all.first()
    val spottedHere = animatronics.filter { it.camId == activeNode.id }

    val pulse = rememberInfiniteTransition(label = "cctv_motion")
    val recAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(if (disableFlashing) 1400 else 700), RepeatMode.Reverse),
        label = "rec_dot",
    )
    val cameraPan by pulse.animateFloat(
        initialValue = -0.06f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(tween(6400, easing = LinearEasing), RepeatMode.Reverse),
        label = "camera_sweep",
    )
    val wavePhase by pulse.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase",
    )

    val feedDrawable = when (activeNode.id) {
        "CAM_3" -> R.drawable.img_janitor_closet_1797276708217
        "CAM_5" -> R.drawable.img_backstage_1797276707709
        "CAM_7" -> R.drawable.img_parts_service_1797276707585
        else -> R.drawable.img_security_office_1797276706828
    }

    val nightVisionMatrix = ColorMatrix().apply {
        setToSaturation(0.15f)
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(10.dp)
            .testTag("camera_tablet_overlay"),
        color = AbyssBlack.copy(alpha = 0.95f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, BorderSteel),
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Left: Procedural + Backdrop Hybrid CCTV Feed
            Box(
                modifier = Modifier
                    .weight(1.38f)
                    .fillMaxHeight()
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, if (nightVisionActive) PhosphorGreen else BorderSteel, RoundedCornerShape(8.dp)),
            ) {
                if (!activeNode.audioOnly) {
                    Image(
                        painter = painterResource(feedDrawable),
                        contentDescription = "CCTV Feed ${activeNode.roomName}",
                        contentScale = ContentScale.Crop,
                        colorFilter = if (nightVisionActive) ColorFilter.colorMatrix(nightVisionMatrix) else null,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (isJammed) 0.12f else if (nightVisionActive) 0.56f else 0.42f),
                    )
                }

                // Dynamic Procedural Architectural Scene + Animatronic Silhouettes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawProceduralCameraScene(
                        camId = activeNode.id,
                        spotted = spottedHere,
                        endoProximity = endoProximity,
                        nightVision = nightVisionActive,
                        panShift = cameraPan,
                        wavePhase = wavePhase,
                        disableFlashing = disableFlashing,
                    )
                }

                if (nightVisionActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PhosphorGreen.copy(alpha = 0.14f)),
                    )
                }

                CrtOverlay(
                    staticIntensity = if (spottedHere.isNotEmpty()) 0.17f else 0.08f,
                    isJammed = isJammed,
                    disableStatic = disableStatic,
                    disableFlashing = disableFlashing,
                )

                // Top-left REC badge & feed title
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .alpha(recAlpha)
                            .clip(CircleShape)
                            .background(CrimsonAlert),
                    )
                    Text(
                        text = "${activeNode.id.replace("_", " ")} • ${activeNode.roomName.uppercase()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (nightVisionActive) PhosphorGreen else GhostWhite,
                    )
                }

                // Top-right clock & power + NV toggle
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = if (nightVisionActive) PhosphorGreen.copy(alpha = 0.22f) else MonitorSlate.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (nightVisionActive) PhosphorGreen else BorderSteel,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToggleNightVision() }
                            .testTag("btn_night_vision"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Nightlight,
                                contentDescription = "Toggle Night Vision",
                                tint = if (nightVisionActive) PhosphorGreen else DimSilver,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (nightVisionActive) "NV ON" else "NV OFF",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (nightVisionActive) PhosphorGreen else GhostWhite,
                            )
                        }
                    }

                    Text(
                        text = "$formattedClock | ${powerPercent.toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberPower,
                    )
                }

                // Threat alert / Jammed banner
                if (isJammed) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Signal jammed",
                            tint = PurpleGuyViolet,
                            modifier = Modifier.size(38.dp),
                        )
                        Text(
                            text = "SIGNAL JAMMED BY PURPLE GUY",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PurpleGuyViolet,
                        )
                    }
                } else if (spottedHere.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        color = CrimsonAlert.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Animatronic detected",
                                tint = GhostWhite,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "MOTION: ${spottedHere.joinToString { it.name.uppercase() }}",
                                style = MaterialTheme.typography.labelLarge,
                                color = GhostWhite,
                            )
                        }
                    }
                }

                // Bottom-left Audio Lure button with efficiency badge
                Button(
                    onClick = onTriggerAudioLure,
                    colors = ButtonDefaults.buttonColors(containerColor = MonitorSlate.copy(alpha = 0.92f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .defaultMinSize(minHeight = 48.dp)
                        .border(1.dp, PhosphorGreen, RoundedCornerShape(8.dp))
                        .testTag("btn_audio_lure"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = "Play Audio Lure",
                        tint = PhosphorGreen,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "AUDIO LURE ($audioLureEfficiency%)",
                        color = PhosphorGreen,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            // Right: Interactive Pizzeria Floor Map
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .padding(top = 10.dp, end = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "FACILITY CCTV MAP",
                        style = MaterialTheme.typography.titleLarge,
                        color = PhosphorGreen,
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_close_camera_tablet"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close camera monitor",
                            tint = GhostWhite,
                        )
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MonitorSlate)
                        .border(1.dp, BorderSteel, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                ) {
                    val mapW = maxWidth
                    val mapH = maxHeight

                    // Floorplan blueprint lines behind nodes
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val lineColor = BorderSteel.copy(alpha = 0.55f)
                        drawRect(color = lineColor, style = Stroke(width = 1.5.dp.toPx()))
                        drawLine(
                            color = lineColor,
                            start = Offset(size.width * 0.25f, size.height * 0.52f),
                            end = Offset(size.width * 0.72f, size.height * 0.52f),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(size.width * 0.30f, size.height * 0.52f),
                            end = Offset(size.width * 0.30f, size.height * 0.92f),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawLine(
                            color = lineColor,
                            start = Offset(size.width * 0.70f, size.height * 0.52f),
                            end = Offset(size.width * 0.70f, size.height * 0.92f),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    FacilityCameras.all.forEach { cam ->
                        val isSelected = cam.id == selectedCamId
                        val hasThreat = animatronics.any { it.camId == cam.id }
                        val chipBg = when {
                            isSelected -> PhosphorGreen
                            hasThreat -> CrimsonAlert.copy(alpha = 0.85f)
                            else -> PanelSteel
                        }
                        val chipFg = if (isSelected) AbyssBlack else GhostWhite

                        Box(
                            modifier = Modifier
                                .offset(
                                    x = (mapW - 56.dp) * cam.mapX,
                                    y = (mapH - 40.dp) * cam.mapY,
                                )
                                .defaultMinSize(minWidth = 52.dp, minHeight = 36.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(chipBg)
                                .border(
                                    1.dp,
                                    if (hasThreat) CrimsonAlert else BorderSteel,
                                    RoundedCornerShape(4.dp),
                                )
                                .clickable { onSelectCam(cam.id) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                .testTag("cam_node_${cam.id.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = cam.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = chipFg,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp),
                        color = AbyssBlack,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberPower),
                    ) {
                        Text(
                            text = "YOU / OFFICE",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberPower,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawProceduralCameraScene(
    camId: String,
    spotted: List<AnimatronicNetworkState>,
    endoProximity: Float,
    nightVision: Boolean,
    panShift: Float,
    wavePhase: Float,
    disableFlashing: Boolean,
) {
    val w = size.width
    val h = size.height
    val shiftX = w * panShift
    val tint = if (nightVision) Color(0xFF39FF14) else Color(0xFF9EA7B3)

    // 1. Room-specific architectural silhouettes & props
    when (camId) {
        "CAM_1A" -> {
            // Show Stage spotlights & arched curtains
            val spotFlicker = if (disableFlashing) 0.22f else 0.16f + 0.08f * sin(wavePhase * 2f)
            listOf(0.25f, 0.50f, 0.75f).forEach { cx ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tint.copy(alpha = spotFlicker), Color.Transparent),
                        center = Offset(w * cx + shiftX, h * 0.35f),
                        radius = w * 0.24f,
                    ),
                    center = Offset(w * cx + shiftX, h * 0.35f),
                    radius = w * 0.24f,
                )
            }
            // Stage platform edge
            drawRect(
                color = Color(0xFF1A1E28).copy(alpha = 0.8f),
                topLeft = Offset(0f, h * 0.76f),
                size = Size(w, h * 0.24f),
            )
            // Star bunting along top
            for (i in 0..8) {
                val sx = (w * (0.08f + i * 0.11f)) + shiftX * 0.5f
                drawCircle(color = AmberPower.copy(alpha = 0.35f), radius = 3.dp.toPx(), center = Offset(sx, h * 0.14f))
            }
        }
        "CAM_1B" -> {
            // Dining area checkered floor & long party tables
            for (row in 0..2) {
                val ty = h * (0.58f + row * 0.12f)
                drawRect(
                    color = Color(0xFF161A22).copy(alpha = 0.75f),
                    topLeft = Offset(w * 0.12f + shiftX, ty),
                    size = Size(w * 0.76f, h * 0.05f),
                )
            }
        }
        "CAM_1C" -> {
            // Pirate Cove draped purple/dark curtains & "SORRY! OUT OF ORDER" sign
            drawRect(
                color = Color(0xFF28123C).copy(alpha = 0.65f),
                topLeft = Offset(w * 0.15f + shiftX, h * 0.08f),
                size = Size(w * 0.32f, h * 0.72f),
            )
            drawRect(
                color = Color(0xFF28123C).copy(alpha = 0.65f),
                topLeft = Offset(w * 0.53f + shiftX, h * 0.08f),
                size = Size(w * 0.32f, h * 0.72f),
            )
            drawRect(
                color = Color(0xFF1C202B),
                topLeft = Offset(w * 0.68f + shiftX, h * 0.62f),
                size = Size(w * 0.22f, h * 0.14f),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
        "CAM_2A", "CAM_2B", "CAM_4A", "CAM_4B" -> {
            // Corridor perspective walls & ceiling fluorescent tube
            val corridor = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.32f + shiftX, h * 0.22f)
                lineTo(w * 0.32f + shiftX, h * 0.78f)
                lineTo(0f, h)
                close()
            }
            drawPath(corridor, color = Color(0xFF0A0D12).copy(alpha = 0.78f))
            val rightWall = Path().apply {
                moveTo(w, 0f)
                lineTo(w * 0.68f + shiftX, h * 0.22f)
                lineTo(w * 0.68f + shiftX, h * 0.78f)
                lineTo(w, h)
                close()
            }
            drawPath(rightWall, color = Color(0xFF0A0D12).copy(alpha = 0.78f))
            val tubeAlpha = if (disableFlashing) 0.35f else 0.18f + 0.25f * ((sin(wavePhase * 3f) + 1f) / 2f)
            drawRect(
                color = tint.copy(alpha = tubeAlpha),
                topLeft = Offset(w * 0.42f + shiftX, h * 0.14f),
                size = Size(w * 0.16f, h * 0.03f),
            )
        }
        "CAM_5" -> {
            // Backstage workbench + floor X zone for Prototype Endo-01
            drawLine(
                color = CrimsonAlert.copy(alpha = 0.7f),
                start = Offset(w * 0.42f + shiftX, h * 0.72f),
                end = Offset(w * 0.58f + shiftX, h * 0.84f),
                strokeWidth = 3.dp.toPx(),
            )
            drawLine(
                color = CrimsonAlert.copy(alpha = 0.7f),
                start = Offset(w * 0.58f + shiftX, h * 0.72f),
                end = Offset(w * 0.42f + shiftX, h * 0.84f),
                strokeWidth = 3.dp.toPx(),
            )
            // Endo-01 procedural torso/eyes advancing toward X
            val endoY = h * (0.28f + endoProximity * 0.40f)
            drawAnimatronicSilhouette(
                centerX = w * 0.50f + shiftX,
                baseY = endoY + h * 0.18f,
                scale = 0.55f + endoProximity * 0.45f,
                eyeColor = if (endoProximity >= 0.7f) CrimsonAlert else Color(0xFFE0F7FA),
                hasBunnyEars = false,
                hasHook = false,
            )
        }
        "CAM_6" -> {
            // Kitchen live audio spectrogram
            drawRect(color = AbyssBlack.copy(alpha = 0.92f))
            val bars = 26
            val barW = w / (bars * 1.5f)
            for (i in 0 until bars) {
                val amp = 0.12f + 0.34f * ((sin(wavePhase + i * 0.55f) + 1f) / 2f)
                val bh = h * amp * (if (spotted.isNotEmpty()) 1.45f else 0.7f)
                drawRect(
                    color = if (spotted.isNotEmpty()) CrimsonAlert.copy(alpha = 0.8f) else PhosphorGreen.copy(alpha = 0.65f),
                    topLeft = Offset(w * 0.08f + i * (barW * 1.32f), h * 0.5f - bh / 2f),
                    size = Size(barW, bh),
                )
            }
        }
    }

    // 2. Render silhouettes & eerie glowing eyes for any animatronics on this camera
    if (!camId.equals("CAM_6")) {
        spotted.forEachIndexed { idx, anim ->
            val offsetX = when (spotted.size) {
                1 -> 0.50f
                2 -> if (idx == 0) 0.36f else 0.64f
                else -> 0.28f + idx * 0.22f
            }
            val scale = (0.72f + anim.distanceToOffice * 0.45f).coerceIn(0.65f, 1.25f)
            val eyeColor = when (anim.id) {
                "foxy" -> AmberPower
                "bonnie" -> Color(0xFFD9B8FF)
                "chica" -> Color(0xFFFFE57F)
                else -> GhostWhite
            }
            drawAnimatronicSilhouette(
                centerX = w * offsetX + shiftX,
                baseY = h * 0.84f,
                scale = scale,
                eyeColor = eyeColor,
                hasBunnyEars = anim.id == "bonnie",
                hasHook = anim.id == "foxy",
            )
        }
    }

    // 3. Corner reticle brackets on every camera
    val bracket = 18.dp.toPx()
    val stroke = 2.dp.toPx()
    val reticleColor = tint.copy(alpha = 0.5f)
    drawLine(reticleColor, Offset(12f, 12f), Offset(12f + bracket, 12f), stroke)
    drawLine(reticleColor, Offset(12f, 12f), Offset(12f, 12f + bracket), stroke)
    drawLine(reticleColor, Offset(w - 12f, h - 12f), Offset(w - 12f - bracket, h - 12f), stroke)
    drawLine(reticleColor, Offset(w - 12f, h - 12f), Offset(w - 12f, h - 12f - bracket), stroke)
}

private fun DrawScope.drawAnimatronicSilhouette(
    centerX: Float,
    baseY: Float,
    scale: Float,
    eyeColor: Color,
    hasBunnyEars: Boolean,
    hasHook: Boolean,
) {
    val headR = 26.dp.toPx() * scale
    val bodyW = 64.dp.toPx() * scale
    val bodyH = 82.dp.toPx() * scale
    val headY = baseY - bodyH - headR * 0.7f
    val silhouette = Color(0xFF07080B).copy(alpha = 0.94f)

    // Torso
    drawRoundRect(
        color = silhouette,
        topLeft = Offset(centerX - bodyW / 2f, baseY - bodyH),
        size = Size(bodyW, bodyH),
    )
    // Head
    drawCircle(
        color = silhouette,
        radius = headR,
        center = Offset(centerX, headY),
    )
    if (hasBunnyEars) {
        drawRoundRect(
            color = silhouette,
            topLeft = Offset(centerX - headR * 0.55f, headY - headR * 2.1f),
            size = Size(headR * 0.35f, headR * 1.25f),
        )
        drawRoundRect(
            color = silhouette,
            topLeft = Offset(centerX + headR * 0.2f, headY - headR * 2.1f),
            size = Size(headR * 0.35f, headR * 1.25f),
        )
    } else {
        drawCircle(color = silhouette, radius = headR * 0.34f, center = Offset(centerX - headR * 0.85f, headY - headR * 0.72f))
        drawCircle(color = silhouette, radius = headR * 0.34f, center = Offset(centerX + headR * 0.85f, headY - headR * 0.72f))
    }

    if (hasHook) {
        drawArc(
            color = Color(0xFFB0BEC5),
            startAngle = 180f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(centerX + bodyW * 0.42f, baseY - bodyH * 0.55f),
            size = Size(20.dp.toPx() * scale, 20.dp.toPx() * scale),
            style = Stroke(width = 3.dp.toPx() * scale),
        )
    }

    // Glowing pinprick pupils
    val eyeOffsetX = headR * 0.36f
    val eyeRadius = 4.2.dp.toPx() * scale
    drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(centerX - eyeOffsetX, headY - headR * 0.1f))
    drawCircle(color = eyeColor, radius = eyeRadius, center = Offset(centerX + eyeOffsetX, headY - headR * 0.1f))
    drawCircle(color = Color.Black, radius = eyeRadius * 0.38f, center = Offset(centerX - eyeOffsetX, headY - headR * 0.1f))
    drawCircle(color = Color.Black, radius = eyeRadius * 0.38f, center = Offset(centerX + eyeOffsetX, headY - headR * 0.1f))
}
