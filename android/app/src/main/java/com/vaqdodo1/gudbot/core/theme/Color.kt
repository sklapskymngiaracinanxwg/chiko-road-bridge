package com.vaqdodo1.gudbot.core.theme

import androidx.compose.ui.graphics.Color

const val PRESET_NAME = "CASINO_GOLD"

val BackgroundDeep = Color(0xFF18202A)
val BackgroundNight = Color(0xFF0F1620)
val BackgroundPitch = Color(0xFF0A0E14)
val SurfaceCard = Color(0xFF1E2733)
val SurfaceRaised = Color(0xFF26323F)
val SurfacePlank = Color(0xFF2A2318)
val AccentGold = Color(0xFFF3C344)
val AccentHighlight = Color(0xFFF5D77A)
val AccentDeepGold = Color(0xFFE0A92C)
val CartCrimson = Color(0xFFE75C3B)
val CartTeal = Color(0xFF38B7CA)
val CartGreen = Color(0xFF84CC55)
val TextPrimary = Color(0xFFFFF0D2)
val TextSecondary = Color(0xFFB9AE94)
val TextMuted = Color(0xFF7E8796)
val RailIron = Color(0xFF55606E)
val WoodDark = Color(0xFF3A2F1C)
val WoodFace = Color(0xFF6B4A26)
val BoardField = Color(0xFF1B2430)

val CartColors = listOf(AccentGold, CartCrimson, CartTeal, CartGreen)

fun cartColor(index: Int): Color = CartColors[index.coerceIn(0, CartColors.size - 1)]
