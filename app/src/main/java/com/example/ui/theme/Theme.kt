package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AskoraDarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = TextPrimary,
    primaryContainer = DeepPurpleContainer,
    onPrimaryContainer = OnPurpleContainer,
    secondary = CobaltBlue,
    onSecondary = TextPrimary,
    secondaryContainer = DeepBlueContainer,
    onSecondaryContainer = OnBlueContainer,
    tertiary = LuminousBlue,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = DarkGraySurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkGrayElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = DarkGrayBackground,
    surfaceContainer = DarkGraySurface,
    surfaceContainerHigh = DarkGrayElevated,
    surfaceContainerHighest = DarkGrayHighest,
    outline = DarkGrayBorder,
    outlineVariant = DarkGrayHighest,
    error = ErrorCoral,
    onError = ObsidianBlack,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

val AskoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AskoraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AskoraDarkColorScheme,
        typography = AskoraTypography,
        shapes = AskoraShapes,
        content = content
    )
}
