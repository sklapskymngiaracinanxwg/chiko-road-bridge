package com.vaqdodo1.gudbot.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.theme.AccentHighlight
import com.vaqdodo1.gudbot.core.theme.cartColor

@Composable
fun CartSprite(
    colorIndex: Int,
    express: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val tint = cartColor(colorIndex)
    val label = stringResource(R.string.cart_desc)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val outer = kotlin.math.min(this.size.width, this.size.height) / 2f
            drawCircle(color = tint.copy(alpha = 0.26f), radius = outer * 0.94f)
            drawCircle(
                color = tint,
                radius = outer * 0.90f,
                style = Stroke(width = 3.dp.toPx())
            )
            if (express) {
                drawCircle(
                    color = AccentHighlight,
                    radius = outer * 0.70f,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        Image(
            painter = painterResource(cartDrawable(colorIndex)),
            contentDescription = label,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size * 0.70f)
        )
    }
}

fun cartDrawable(colorIndex: Int): Int = when (colorIndex) {
    0 -> R.drawable.sprite_1
    1 -> R.drawable.sprite_2
    2 -> R.drawable.sprite_3
    else -> R.drawable.sprite_4
}
