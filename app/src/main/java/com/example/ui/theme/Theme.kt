package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FnafDarkColorScheme = darkColorScheme(
    primary = CrimsonAlert,
    onPrimary = GhostWhite,
    primaryContainer = CrimsonGlow.copy(alpha = 0.18f),
    onPrimaryContainer = CrimsonGlow,
    secondary = PurpleGuyViolet,
    onSecondary = GhostWhite,
    secondaryContainer = PurpleGuyDark,
    onSecondaryContainer = GhostWhite,
    tertiary = PhosphorGreen,
    onTertiary = AbyssBlack,
    background = AbyssBlack,
    onBackground = GhostWhite,
    surface = OfficeObsidian,
    onSurface = GhostWhite,
    surfaceVariant = MonitorSlate,
    onSurfaceVariant = DimSilver,
    outline = BorderSteel,
    error = CrimsonAlert,
    onError = GhostWhite,
)

private val FnafShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun FnafOnlineTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FnafDarkColorScheme,
        typography = FnafTypography,
        shapes = FnafShapes,
        content = content,
    )
}
