package com.vaqdodo1.gudbot.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vaqdodo1.gudbot.core.theme.SurfaceRaised
import com.vaqdodo1.gudbot.core.theme.TextMuted

data class StatEntry(
    val label: String,
    val value: String,
    val accent: Color,
    val live: Boolean = false
)

@Composable
fun StatCard(
    entry: StatEntry,
    modifier: Modifier = Modifier,
    valueSize: Int = 22
) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(entry.value) {
        pulse.animateTo(1.1f, tween(160))
        pulse.animateTo(1f, tween(220))
    }
    val shape = RoundedCornerShape(14.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = pulse.value
                scaleY = pulse.value
            }
            .background(SurfaceRaised.copy(alpha = 0.92f), shape)
            .border(1.dp, entry.accent.copy(alpha = 0.34f), shape)
            .padding(horizontal = 8.dp, vertical = 9.dp)
            .semantics {
                stateDescription = entry.value
                if (entry.live) liveRegion = LiveRegionMode.Polite
            }
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(entry.accent, CircleShape)
        )
        Text(
            text = entry.value,
            fontSize = valueSize.sp,
            fontWeight = FontWeight.W800,
            color = entry.accent,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = entry.label,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.W600,
            letterSpacing = 1.1.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
