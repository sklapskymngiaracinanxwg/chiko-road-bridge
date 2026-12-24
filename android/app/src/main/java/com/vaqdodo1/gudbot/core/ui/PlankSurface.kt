package com.vaqdodo1.gudbot.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.SurfaceCard

@Composable
fun PlankSurface(
    modifier: Modifier = Modifier,
    radius: Dp = 20.dp,
    container: Color = SurfaceCard.copy(alpha = 0.96f),
    borderColor: Color = AccentGold.copy(alpha = 0.22f),
    contentPadding: Dp = 18.dp,
    elevation: Dp = 14.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier = modifier
            .shadow(elevation, shape, clip = false, spotColor = Color.Black)
            .clip(shape)
            .background(container)
            .border(1.dp, borderColor, shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            var y = 0f
            val gap = 9.dp.toPx()
            while (y < size.height) {
                drawLine(
                    color = Color.White.copy(alpha = 0.03f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += gap
            }
        }
        Box(modifier = Modifier.padding(contentPadding), content = content)
    }
}
