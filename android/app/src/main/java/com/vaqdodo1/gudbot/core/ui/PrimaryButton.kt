package com.vaqdodo1.gudbot.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vaqdodo1.gudbot.core.theme.AccentDeepGold
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.AccentHighlight
import com.vaqdodo1.gudbot.core.theme.BackgroundDeep
import com.vaqdodo1.gudbot.core.theme.SurfacePlank
import com.vaqdodo1.gudbot.core.theme.TextMuted

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 64.dp,
    fontSize: Int = 20
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = PRESS_LABEL
    )
    val shape = RoundedCornerShape(18.dp)
    val face = if (enabled) {
        Brush.horizontalGradient(listOf(AccentGold, AccentHighlight, AccentDeepGold))
    } else {
        Brush.horizontalGradient(listOf(SurfacePlank, SurfacePlank))
    }
    val gloss = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = if (enabled) 0.16f else 0.0f), Color.Transparent)
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = shape,
        elevation = null,
        contentPadding = PaddingValues(horizontal = 16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = BackgroundDeep,
            disabledContentColor = TextMuted
        ),
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = AccentGold,
                spotColor = AccentGold
            )
            .background(face, shape)
            .background(gloss, shape)
            .semantics { contentDescription = text }
    ) {
        Text(
            text = text,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.W800,
            letterSpacing = 2.4.sp,
            textAlign = TextAlign.Center,
            color = if (enabled) BackgroundDeep else TextMuted
        )
    }
}

private const val PRESS_LABEL = "primary-press"
