package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RobbyLightColorScheme = lightColorScheme(
    primary = RobbyTeal,
    onPrimary = CardWhite,
    primaryContainer = RobbyTealSoft,
    onPrimaryContainer = RobbyTealDark,
    secondary = Marigold,
    onSecondary = InkDark,
    secondaryContainer = MarigoldSoft,
    onSecondaryContainer = MarigoldDark,
    tertiary = CoralPeach,
    onTertiary = CardWhite,
    tertiaryContainer = CoralSoft,
    onTertiaryContainer = InkDark,
    background = CreamBgTop,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = RobbyTealSoft,
    onSurfaceVariant = InkMedium,
    outline = OutlineSoft,
    outlineVariant = RobbyTealSurface
)

val RobbyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RobbyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RobbyLightColorScheme,
        typography = RobbyTypography,
        shapes = RobbyShapes,
        content = content
    )
}
