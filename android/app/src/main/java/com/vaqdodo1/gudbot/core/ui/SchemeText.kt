package com.vaqdodo1.gudbot.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.CartCrimson
import com.vaqdodo1.gudbot.core.theme.CartGreen
import com.vaqdodo1.gudbot.domain.model.Tier

@Composable
fun schemeName(index: Int): String = stringResource(schemeNameRes(index))

@Composable
fun tierLabel(tier: Tier): String = stringResource(
    when (tier) {
        Tier.EASY -> R.string.tier_easy
        Tier.STEADY -> R.string.tier_steady
        Tier.HARD -> R.string.tier_hard
    }
)

fun tierColor(tier: Tier): Color = when (tier) {
    Tier.EASY -> CartGreen
    Tier.STEADY -> AccentGold
    Tier.HARD -> CartCrimson
}

private fun schemeNameRes(index: Int): Int = when (index) {
    0 -> R.string.scheme_1
    1 -> R.string.scheme_2
    2 -> R.string.scheme_3
    3 -> R.string.scheme_4
    4 -> R.string.scheme_5
    5 -> R.string.scheme_6
    6 -> R.string.scheme_7
    else -> R.string.scheme_8
}
