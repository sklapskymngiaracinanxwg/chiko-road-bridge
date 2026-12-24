package com.vaqdodo1.gudbot.presentation.gameover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaqdodo1.gudbot.R
import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.core.di.ServiceLocator
import com.vaqdodo1.gudbot.core.theme.AccentGold
import com.vaqdodo1.gudbot.core.theme.BackgroundDeep
import com.vaqdodo1.gudbot.core.theme.BackgroundNight
import com.vaqdodo1.gudbot.core.theme.CartCrimson
import com.vaqdodo1.gudbot.core.theme.CartGreen
import com.vaqdodo1.gudbot.core.theme.CartTeal
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.ui.PlankSurface
import com.vaqdodo1.gudbot.core.ui.PrimaryButton
import com.vaqdodo1.gudbot.core.ui.ScreenBackground
import com.vaqdodo1.gudbot.core.ui.SecondaryButton
import com.vaqdodo1.gudbot.core.ui.StarRow
import com.vaqdodo1.gudbot.core.ui.StatEntry
import com.vaqdodo1.gudbot.core.ui.StatRow
import com.vaqdodo1.gudbot.domain.model.RoundOutcome
import com.vaqdodo1.gudbot.domain.model.RoundResult

@Composable
fun GameOverScreen(
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onNextScheme: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hasNext = result.won &&
        result.schemeIndex + 1 < GameConfig.SCHEME_COUNT &&
        state.unlockedScheme > result.schemeIndex + 1
    GameOverContent(
        result = result,
        hasNext = hasNext,
        onPlayAgain = onPlayAgain,
        onNextScheme = onNextScheme,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: RoundResult,
    hasNext: Boolean,
    onPlayAgain: () -> Unit,
    onNextScheme: () -> Unit,
    onMenu: () -> Unit
) {
    val entry = remember { Animatable(0.92f) }
    LaunchedEffect(result) {
        entry.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 480f))
    }
    val accent = when (result.outcome) {
        RoundOutcome.FLOW_SECURED -> CartGreen
        RoundOutcome.THREE_WRECKS -> CartCrimson
        RoundOutcome.OUT_OF_SWITCHES -> AccentGold
        RoundOutcome.FLOW_BROKEN -> CartCrimson
    }
    val verdict = stringResource(
        when (result.outcome) {
            RoundOutcome.FLOW_SECURED -> R.string.verdict_secured
            RoundOutcome.THREE_WRECKS -> R.string.verdict_wrecks
            RoundOutcome.OUT_OF_SWITCHES -> R.string.verdict_switches
            RoundOutcome.FLOW_BROKEN -> R.string.verdict_broken
        }
    )
    val subline = when (result.outcome) {
        RoundOutcome.THREE_WRECKS -> stringResource(
            R.string.sub_lane_down,
            result.lastWreckLane.coerceAtLeast(1)
        )
        RoundOutcome.OUT_OF_SWITCHES -> stringResource(R.string.sub_levers_dry)
        else -> stringResource(
            R.string.sub_carts_home,
            result.safeCarts,
            result.totalCarts
        )
    }

    val statEntries = buildList {
        if (result.safeCarts > 0) {
            add(
                StatEntry(
                    label = stringResource(R.string.stat_safe_carts),
                    value = result.safeCarts.toString(),
                    accent = CartTeal
                )
            )
        }
        if (result.switchesLeft > 0) {
            add(
                StatEntry(
                    label = stringResource(R.string.stat_switches_left),
                    value = result.switchesLeft.toString(),
                    accent = AccentGold
                )
            )
        }
        if (result.flowPoints > 0) {
            add(
                StatEntry(
                    label = stringResource(R.string.stat_flow_points),
                    value = result.flowPoints.toString(),
                    accent = CartGreen
                )
            )
        }
    }

    ScreenBackground(
        overlay = listOf(
            0f to BackgroundNight.copy(alpha = 0.90f),
            0.5f to BackgroundDeep.copy(alpha = 0.86f),
            1f to BackgroundNight.copy(alpha = 0.94f)
        ),
        glow = accent.copy(alpha = 0.07f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            PlankSurface(
                modifier = Modifier
                    .widthIn(max = 344.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = entry.value
                        scaleY = entry.value
                    },
                radius = 24.dp,
                borderColor = accent.copy(alpha = 0.40f),
                contentPadding = 22.dp,
                elevation = 20.dp
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = verdict,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.W800,
                        letterSpacing = 1.2.sp,
                        color = accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subline,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 1.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    StarRow(
                        earned = result.stars,
                        total = GameConfig.STARS_PER_SCHEME
                    )
                    if (statEntries.size >= 2) {
                        Spacer(modifier = Modifier.height(18.dp))
                        StatRow(entries = statEntries)
                    }
                    if (result.newBest) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = stringResource(R.string.new_best),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.W800,
                            letterSpacing = 2.sp,
                            color = CartGreen,
                            modifier = Modifier
                                .background(
                                    CartGreen.copy(alpha = 0.14f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.widthIn(max = 344.dp).fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PrimaryButton(
                        text = stringResource(R.string.play_again),
                        onClick = onPlayAgain,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (hasNext) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SecondaryButton(
                            text = stringResource(R.string.next_scheme),
                            onClick = onNextScheme,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryButton(
                        text = stringResource(R.string.menu),
                        onClick = onMenu,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
