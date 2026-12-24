package com.vaqdodo1.gudbot.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 44.sp,
        lineHeight = 50.sp,
        fontWeight = FontWeight.W800,
        letterSpacing = 2.4.sp,
        color = TextPrimary
    ),
    displaySmall = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.W800,
        letterSpacing = 1.2.sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.W800,
        letterSpacing = 0.8.sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = 0.4.sp,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = 0.2.sp,
        color = TextSecondary
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = 0.6.sp,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = 1.6.sp,
        color = TextPrimary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.W600,
        letterSpacing = 2.4.sp,
        color = TextMuted
    )
)
