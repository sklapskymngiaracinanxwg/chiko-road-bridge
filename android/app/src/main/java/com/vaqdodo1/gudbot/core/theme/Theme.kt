package com.vaqdodo1.gudbot.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ChikoColorScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = BackgroundDeep,
    primaryContainer = SurfacePlank,
    onPrimaryContainer = AccentHighlight,
    secondary = CartTeal,
    onSecondary = BackgroundDeep,
    secondaryContainer = SurfaceRaised,
    onSecondaryContainer = TextPrimary,
    tertiary = CartGreen,
    onTertiary = BackgroundDeep,
    background = BackgroundDeep,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    error = CartCrimson,
    onError = BackgroundDeep,
    outline = WoodDark,
    outlineVariant = RailIron,
    scrim = BackgroundPitch
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChikoColorScheme,
        typography = AppTypography,
        content = content
    )
}
