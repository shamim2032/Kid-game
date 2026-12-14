package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val FunKidsColorScheme = darkColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    primaryContainer = SkyLight,
    onPrimaryContainer = SkyBlueDark,
    secondary = SunshineYellow,
    onSecondary = InkDark,
    secondaryContainer = SunshineLight,
    onSecondaryContainer = InkDark,
    tertiary = MintGreen,
    onTertiary = Color.White,
    tertiaryContainer = MintLight,
    onTertiaryContainer = MintGreenDark,
    background = BlackBackground,
    onBackground = Color.White,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = DarkPillSurface,
    onSurfaceVariant = LightTextMuted,
    error = CoralRed,
    onError = Color.White,
    outline = SoftBorder,
)

val FunKidsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun FunKidsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FunKidsColorScheme,
        typography = AppTypography,
        shapes = FunKidsShapes,
        content = content,
    )
}
