package com.vaqdodo1.gudbot.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.WoodDark

@Composable
fun StarRow(
    earned: Int,
    total: Int,
    modifier: Modifier = Modifier,
    glyphSize: Int = 34,
    spacing: Dp = 12.dp
) {
    val glyph = stringResource(R.string.star_glyph)
    val state = stringResource(R.string.stars_state, earned, total)
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.semantics { stateDescription = state }
    ) {
        for (index in 0 until total) {
            Text(
                text = glyph,
                fontSize = glyphSize.sp,
                color = if (index < earned) AccentGold else WoodDark
            )
        }
    }
}
