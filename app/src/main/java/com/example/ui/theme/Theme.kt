package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HopingMoneyDarkColorScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = TextPrimary,
    primaryContainer = AccentPurple,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = BgAbyssNavy,
    secondaryContainer = BgMidIndigo,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldBright,
    onTertiary = BgAbyssNavy,
    background = BgAbyssNavy,
    onBackground = TextPrimary,
    surface = BgDarkNavy,
    onSurface = TextPrimary,
    surfaceVariant = BgMidIndigo,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle,
    error = StatusError,
    onError = TextPrimary
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HopingMoneyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HopingMoneyDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
