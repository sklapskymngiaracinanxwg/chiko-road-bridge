package com.vaqdodo1.gudbot.presentation.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.di.ServiceLocator
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.BackgroundDeep
import com.vaqdodo1.gudbot.core.theme.CartTeal
import com.vaqdodo1.gudbot.core.theme.SurfaceCard
import com.vaqdodo1.gudbot.core.theme.SurfacePlank
import com.vaqdodo1.gudbot.core.theme.TextMuted
import com.vaqdodo1.gudbot.core.theme.TextPrimary
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.ui.PrimaryButton
import com.vaqdodo1.gudbot.core.ui.ScreenBackground
import com.vaqdodo1.gudbot.core.ui.SecondaryButton
import com.vaqdodo1.gudbot.core.ui.StatEntry
import com.vaqdodo1.gudbot.core.ui.StatRow
import com.vaqdodo1.gudbot.core.ui.schemeName

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MenuContent(
        state = state,
        onPlay = { onPlay(state.nextSchemeIndex) },
        onLevels = onLevels,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val entry = remember { Animatable(0f) }
    LaunchedEffect(state.nextSchemeIndex) {
        entry.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
    }

    ScreenBackground(
        overlay = listOf(
            0f to BackgroundDeep.copy(alpha = 0.34f),
            0.46f to Color.Transparent,
            1f to BackgroundDeep.copy(alpha = 0.92f)
        ),
        glow = AccentGold.copy(alpha = 0.07f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val baseY = size.height * 0.80f
                    val deckWidth = size.width * 0.34f
                    drawRoundRect(
                        color = SurfacePlank,
                        topLeft = Offset(size.width * 0.06f, baseY),
                        size = Size(deckWidth, 12.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    rotate(
                        degrees = -32f,
                        pivot = Offset(size.width * 0.60f, baseY)
                    ) {
                        drawRoundRect(
                            color = SurfacePlank,
                            topLeft = Offset(size.width * 0.60f, baseY),
                            size = Size(deckWidth, 12.dp.toPx()),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                    val arc = Path()
                    arc.moveTo(size.width * 0.06f, baseY)
                    arc.quadraticTo(
                        size.width * 0.46f,
                        baseY - size.height * 0.30f,
                        size.width * 0.94f,
                        baseY
                    )
                    drawPath(
                        path = arc,
                        color = AccentGold.copy(alpha = 0.40f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.logo_desc),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(118.dp)
                )
            }

            val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = (1f - entry.value) * 28.dp.toPx()
                        alpha = 0.3f + 0.7f * entry.value
                    }
                    .shadow(16.dp, sheetShape, clip = false)
                    .clip(sheetShape)
                    .background(SurfaceCard.copy(alpha = 0.96f))
                    .border(1.dp, AccentGold.copy(alpha = 0.20f), sheetShape)
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.menu_title),
                    fontSize = 24.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.W800,
                    letterSpacing = 1.2.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.menu_tagline),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W600,
                    letterSpacing = 1.8.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        R.string.menu_next_scheme,
                        state.nextSchemeIndex + 1,
                        schemeName(state.nextSchemeIndex)
                    ),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W700,
                    letterSpacing = 1.0.sp,
                    color = AccentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.bestFlow > 0 && state.schemesCleared > 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                    StatRow(
                        entries = listOf(
                            StatEntry(
                                label = stringResource(R.string.stat_best_flow),
                                value = state.bestFlow.toString(),
                                accent = AccentGold
                            ),
                            StatEntry(
                                label = stringResource(R.string.stat_schemes_cleared),
                                value = state.schemesCleared.toString(),
                                accent = CartTeal
                            )
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.menu_hint),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W600,
                    letterSpacing = 1.0.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                PrimaryButton(
                    text = stringResource(R.string.play),
                    onClick = onPlay,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.levels),
                        onClick = onLevels,
                        modifier = Modifier.weight(1f)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        SecondaryButton(
                            text = stringResource(R.string.tutorial),
                            onClick = onTutorial,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!state.tutorialSeen) {
                            Text(
                                text = stringResource(R.string.new_tag),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.W800,
                                letterSpacing = 1.sp,
                                color = BackgroundDeep,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 4.dp)
                                    .background(AccentGold, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryButton(
                    text = stringResource(R.string.settings),
                    onClick = onSettings,
                    accent = TextMuted,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
