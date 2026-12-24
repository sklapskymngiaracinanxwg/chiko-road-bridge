package com.vaqdodo1.gudbot.presentation.tutorial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.vaqdodo1.gudbot.core.theme.BackgroundNight
import com.vaqdodo1.gudbot.core.theme.CartCrimson
import com.vaqdodo1.gudbot.core.theme.TextMuted
import com.vaqdodo1.gudbot.core.theme.TextPrimary
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.theme.WoodDark
import com.vaqdodo1.gudbot.core.ui.BoardCanvas
import com.vaqdodo1.gudbot.core.ui.CartSprite
import com.vaqdodo1.gudbot.core.ui.PrimaryButton
import com.vaqdodo1.gudbot.core.ui.RoundIconButton
import com.vaqdodo1.gudbot.core.ui.ScreenBackground
import com.vaqdodo1.gudbot.core.ui.ScreenHeader
import com.vaqdodo1.gudbot.core.ui.SecondaryButton
import kotlin.math.floor

@Composable
fun TutorialPanel(onMenu: () -> Unit) {
    val viewModel: TutorialViewModel = viewModel(factory = ServiceLocator.factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TutorialContent(
        state = state,
        onCellTap = viewModel::onCellTap,
        onRoll = viewModel::onRoll,
        onNext = viewModel::onNext,
        onDone = {
            viewModel.onDone()
            onMenu()
        },
        onMenu = onMenu
    )
}

@Composable
private fun TutorialContent(
    state: TutorialUiState,
    onCellTap: (Int, Int) -> Unit,
    onRoll: () -> Unit,
    onNext: () -> Unit,
    onDone: () -> Unit,
    onMenu: () -> Unit
) {
    val title = stringResource(
        when (state.step) {
            0 -> R.string.tut_1_title
            1 -> R.string.tut_2_title
            else -> R.string.tut_3_title
        }
    )
    val body = stringResource(
        when (state.step) {
            0 -> R.string.tut_1_body
            1 -> R.string.tut_2_body
            else -> R.string.tut_3_body
        }
    )

    ScreenBackground(
        overlay = listOf(
            0f to BackgroundDeep.copy(alpha = 0.90f),
            0.5f to BackgroundNight.copy(alpha = 0.84f),
            1f to BackgroundDeep.copy(alpha = 0.94f)
        ),
        glow = AccentGold.copy(alpha = 0.06f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.tutorial_title),
                subtitle = stringResource(R.string.step_counter, state.step + 1, 3),
                leading = {
                    RoundIconButton(
                        painter = painterResource(R.drawable.icon_home),
                        label = stringResource(R.string.home_desc),
                        onClick = onMenu
                    )
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.W800,
                letterSpacing = 1.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.W500,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            if (state.step == 1 && !state.bridgeToggled) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.tut_2_lock),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.W700,
                    letterSpacing = 1.4.sp,
                    color = AccentGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.step == 2 && state.wrecks > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.status_wreck, 2),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.W700,
                    letterSpacing = 1.4.sp,
                    color = CartCrimson,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            BoxWithConstraints(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val rows = state.cells.size
                val cols = state.cells.firstOrNull()?.size ?: 0
                if (rows > 0 && cols > 0) {
                    val frame = 10.dp
                    val widthLimit = if (maxWidth < 260.dp) maxWidth else 260.dp
                    val byWidth = (widthLimit - frame * 2) / cols
                    val byHeight = (maxHeight - frame * 2) / rows
                    val raw = if (byWidth < byHeight) byWidth else byHeight
                    BoardCanvas(
                        cells = state.cells,
                        carts = state.carts,
                        queue = state.queue,
                        ghosts = emptyList(),
                        cellSize = floor(raw.value).dp,
                        frame = frame,
                        showMarkers = true,
                        moveMillis = 500,
                        interactive = true,
                        onCellTap = onCellTap
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (state.step == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (index in 0 until 4) {
                        CartSprite(colorIndex = index, express = false, size = 34.dp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.tut_colours),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.W600,
                    letterSpacing = 1.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (index in 0 until 3) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                if (index == state.step) AccentGold else WoodDark,
                                CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SecondaryButton(
                    text = stringResource(R.string.roll),
                    onClick = onRoll,
                    enabled = !state.running,
                    height = 52.dp,
                    modifier = Modifier.weight(1f)
                )
                if (state.step < 2) {
                    PrimaryButton(
                        text = stringResource(R.string.next),
                        onClick = onNext,
                        enabled = state.canAdvance,
                        height = 52.dp,
                        fontSize = 17,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    PrimaryButton(
                        text = stringResource(R.string.done),
                        onClick = onDone,
                        height = 52.dp,
                        fontSize = 17,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
