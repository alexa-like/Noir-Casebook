package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NoirColorScheme = darkColorScheme(
    primary = BrassAmber,
    onPrimary = NoirObsidian,
    primaryContainer = BrassMuted,
    onPrimaryContainer = ParchmentIvory,
    secondary = MoonlightBlue,
    onSecondary = NoirObsidian,
    secondaryContainer = NoirElevated,
    onSecondaryContainer = ParchmentIvory,
    tertiary = CrimsonClue,
    onTertiary = ParchmentIvory,
    background = NoirObsidian,
    onBackground = ParchmentIvory,
    surface = NoirCharcoal,
    onSurface = ParchmentIvory,
    surfaceVariant = NoirSlate,
    onSurfaceVariant = FogSilver,
    surfaceContainerLowest = NoirObsidian,
    surfaceContainerLow = NoirCharcoal,
    surfaceContainer = NoirSlate,
    surfaceContainerHigh = NoirElevated,
    outline = NoirOutline,
    outlineVariant = NoirOutline.copy(alpha = 0.5f),
    error = CrimsonClue,
    onError = ParchmentIvory
)

val NoirShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NoirCasebookTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NoirColorScheme,
        typography = NoirTypography,
        shapes = NoirShapes,
        content = content
    )
}
