package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PlayfulColorScheme = lightColorScheme(
    primary = BerryPurple,
    onPrimary = Color.White,
    primaryContainer = SoftLavenderContainer,
    onPrimaryContainer = BerryPurpleDark,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = SoftMintContainer,
    onSecondaryContainer = TealDark,
    tertiary = SunnyTertiary,
    onTertiary = InkPrimary,
    tertiaryContainer = SoftSunContainer,
    onTertiaryContainer = SunnyDark,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = CreamSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftLavenderContainer,
    onSurfaceVariant = InkSecondary,
    outline = SoftOutline,
    error = ToyRed,
    onError = Color.White
)

private val PlayfulShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlayfulColorScheme,
        typography = AppTypography,
        shapes = PlayfulShapes,
        content = content
    )
}
