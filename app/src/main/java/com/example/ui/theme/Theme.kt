package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ForfettarioLightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = OnNavyText,
    primaryContainer = DeepNavyElevated,
    onPrimaryContainer = OnNavyText,
    secondary = EmeraldGreen,
    onSecondary = Color.White,
    secondaryContainer = EmeraldTint,
    onSecondaryContainer = EmeraldGreenDark,
    tertiary = AmberWarning,
    onTertiary = Color.White,
    tertiaryContainer = AmberTint,
    onTertiaryContainer = AmberWarningDark,
    error = CoralRed,
    onError = Color.White,
    errorContainer = CoralTint,
    onErrorContainer = CoralRedDark,
    background = SlateBackground,
    onBackground = SlateTextPrimary,
    surface = SurfaceWhite,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateBorder,
    outlineVariant = SlateBorder
)

val ForfettarioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Forfettario2026Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ForfettarioLightColorScheme,
        typography = ForfettarioTypography,
        shapes = ForfettarioShapes,
        content = content
    )
}
