package com.vaqdodo1.gudbot.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.SurfaceCard
import com.vaqdodo1.gudbot.core.theme.SurfaceRaised
import com.vaqdodo1.gudbot.core.theme.TextMuted
import com.vaqdodo1.gudbot.core.theme.TextPrimary

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    accent: Color = AccentGold
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = PRESS_LABEL
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        border = BorderStroke(1.dp, if (enabled) accent.copy(alpha = 0.34f) else Color.Transparent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (enabled) SurfaceRaised.copy(alpha = 0.92f) else SurfaceCard,
            contentColor = TextPrimary,
            disabledContainerColor = SurfaceCard,
            disabledContentColor = TextMuted
        ),
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { contentDescription = text }
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.W700,
            letterSpacing = 1.6.sp,
            textAlign = TextAlign.Center,
            color = if (enabled) TextPrimary else TextMuted
        )
    }
}

private const val PRESS_LABEL = "secondary-press"
