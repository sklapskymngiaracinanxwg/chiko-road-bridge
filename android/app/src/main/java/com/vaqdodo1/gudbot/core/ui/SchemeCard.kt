package com.vaqdodo1.gudbot.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.SurfaceCard
import com.vaqdodo1.gudbot.core.theme.TextMuted
import com.vaqdodo1.gudbot.core.theme.TextPrimary
import com.vaqdodo1.gudbot.domain.model.Scheme

@Composable
fun SchemeCard(
    scheme: Scheme,
    stars: Int,
    locked: Boolean,
    played: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val tier = tierColor(scheme.tier)
    val stateLabel = stringResource(
        if (locked) R.string.locked_state else R.string.unlocked_state
    )
    Box(
        modifier = modifier
            .background(SurfaceCard.copy(alpha = 0.94f), shape)
            .border(
                1.dp,
                if (locked) TextMuted.copy(alpha = 0.18f) else AccentGold.copy(alpha = 0.36f),
                shape
            )
            .clickable(enabled = !locked, onClick = onClick)
            .semantics { stateDescription = stateLabel }
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (locked) 0.45f else 1f)
        ) {
            Text(
                text = stringResource(R.string.scheme_index, scheme.index + 1),
                fontSize = 11.sp,
                fontWeight = FontWeight.W700,
                letterSpacing = 1.8.sp,
                color = tier
            )
            Text(
                text = schemeName(scheme.index),
                fontSize = 14.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.W700,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = tierLabel(scheme.tier),
                fontSize = 10.sp,
                fontWeight = FontWeight.W700,
                letterSpacing = 1.4.sp,
                color = tier
            )
            Text(
                text = stringResource(
                    R.string.scheme_flow,
                    scheme.cartCount,
                    scheme.colourCount
                ),
                fontSize = 10.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 0.6.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
            if (locked) {
                Text(
                    text = stringResource(R.string.locked_hint, scheme.index),
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.W600,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (played) {
                StarRow(
                    earned = stars,
                    total = 3,
                    glyphSize = 15,
                    spacing = 4.dp
                )
            } else {
                Text(
                    text = stringResource(R.string.not_run_yet),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.W600,
                    letterSpacing = 1.2.sp,
                    color = TextMuted
                )
            }
        }
    }
}
