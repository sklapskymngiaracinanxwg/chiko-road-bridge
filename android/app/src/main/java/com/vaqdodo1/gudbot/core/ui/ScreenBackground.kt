package com.vaqdodo1.gudbot.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.BackgroundDeep

@Composable
fun ScreenBackground(
    overlay: List<Pair<Float, Color>>,
    modifier: Modifier = Modifier,
    glow: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize().background(BackgroundDeep)) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(colorStops = overlay.toTypedArray()))
        )
        if (glow != Color.Transparent) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(glow, Color.Transparent),
                            radius = 900f
                        )
                    )
            )
        }
        content()
    }
}
