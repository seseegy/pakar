package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PakarLightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = Color.White,
    primaryContainer = PinkPastel,
    onPrimaryContainer = PinkPrimaryDark,
    secondary = PinkAccent,
    onSecondary = Color.White,
    secondaryContainer = PinkSurfaceVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    tertiaryContainer = SuccessPastel,
    onTertiaryContainer = SuccessGreen,
    background = PinkBackground,
    onBackground = TextPrimary,
    surface = PinkSurface,
    onSurface = TextPrimary,
    surfaceVariant = PinkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = PinkOutline,
    outlineVariant = PinkPastel,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorPastel,
    onErrorContainer = ErrorRed
)

private val PakarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PakarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PakarLightColorScheme,
        typography = PakarTypography,
        shapes = PakarShapes,
        content = content
    )
}
