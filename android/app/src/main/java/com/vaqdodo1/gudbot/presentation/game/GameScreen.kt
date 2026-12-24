package com.vaqdodo1.gudbot.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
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
import com.vaqdodo1.gudbot.core.theme.SurfaceCard
import com.vaqdodo1.gudbot.core.theme.TextSecondary
import com.vaqdodo1.gudbot.core.ui.BoardCanvas
import com.vaqdodo1.gudbot.core.ui.PrimaryButton
import com.vaqdodo1.gudbot.core.ui.RoundIconButton
import com.vaqdodo1.gudbot.core.ui.ScreenBackground
import com.vaqdodo1.gudbot.core.ui.ScreenHeader
import com.vaqdodo1.gudbot.core.ui.SecondaryButton
import com.vaqdodo1.gudbot.core.ui.StatEntry
import com.vaqdodo1.gudbot.core.ui.StatRow
import com.vaqdodo1.gudbot.core.ui.schemeName
import com.vaqdodo1.gudbot.domain.model.RoundResult
import com.vaqdodo1.gudbot.presentation.dialog.PauseDialog
import kotlin.math.floor

@Composable
fun GameScreen(
    schemeIndex: Int,
    runId: Int,
    onRoundFinished: (RoundResult) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(runId) {
        viewModel.attach(schemeIndex, runId)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is GameEvent.RoundFinished -> onRoundFinished(event.result)
            }
        }
    }

    DisposableEffect(runId) {
        onDispose { viewModel.pause() }
    }

    GameContent(
        state = state,
        onCellTap = viewModel::onCellTap,
        onRoll = viewModel::onRoll,
        onScout = viewModel::onScout,
        onHalt = viewModel::onHalt,
        onPause = viewModel::openPause,
        onResume = viewModel::closePause,
        onRestart = viewModel::restartRound,
        onMenu = onMenu
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onCellTap: (Int, Int) -> Unit,
    onRoll: () -> Unit,
    onScout: () -> Unit,
    onHalt: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit
) {
    ScreenBackground(
        overlay = listOf(
            0f to BackgroundDeep.copy(alpha = 0.88f),
            0.55f to BackgroundNight.copy(alpha = 0.82f),
            1f to BackgroundDeep.copy(alpha = 0.94f)
        ),
        glow = AccentGold.copy(alpha = 0.05f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp)
        ) {
            ScreenHeader(
                title = schemeName(state.schemeIndex),
                subtitle = stringResource(
                    R.string.scheme_counter,
                    state.schemeIndex + 1,
                    GameConfig.SCHEME_COUNT
                ),
                leading = {
                    RoundIconButton(
                        painter = painterResource(R.drawable.icon_home),
                        label = stringResource(R.string.home_desc),
                        onClick = onMenu
                    )
                },
                trailing = {
                    RoundIconButton(
                        painter = painterResource(R.drawable.icon_pause),
                        label = stringResource(R.string.pause_desc),
                        onClick = onPause
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            StatRow(
                valueSize = 20,
                entries = listOf(
                    StatEntry(
                        label = stringResource(R.string.stat_switches),
                        value = state.switchesLeft.toString(),
                        accent = AccentGold,
                        live = true
                    ),
                    StatEntry(
                        label = stringResource(R.string.stat_wrecks),
                        value = stringResource(
                            R.string.ratio,
                            state.wrecks,
                            GameConfig.MAX_WRECKS
                        ),
                        accent = when (state.wrecks) {
                            0 -> CartGreen
                            1 -> AccentGold
                            else -> CartCrimson
                        },
                        live = true
                    ),
                    StatEntry(
                        label = stringResource(R.string.stat_safe),
                        value = stringResource(
                            R.string.ratio,
                            state.safeCarts,
                            state.totalCarts
                        ),
                        accent = CartTeal,
                        live = true
                    )
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusText(state),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 0.8.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )

            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val rows = state.cells.size
                val cols = state.cells.firstOrNull()?.size ?: 0
                if (rows > 0 && cols > 0) {
                    val frame = 12.dp
                    val widthLimit = if (maxWidth < 360.dp) maxWidth else 360.dp
                    val byWidth = (widthLimit - frame * 2) / cols
                    val byHeight = (maxHeight - frame * 2) / rows
                    val raw = if (byWidth < byHeight) byWidth else byHeight
                    val cell = floor(raw.value).dp
                    BoardCanvas(
                        cells = state.cells,
                        carts = state.carts,
                        queue = state.queue,
                        ghosts = state.ghosts,
                        cellSize = cell,
                        frame = frame,
                        showMarkers = state.routeMarkers,
                        moveMillis = (state.tickMs - 40L).coerceAtLeast(140L).toInt(),
                        interactive = state.phase != GamePhase.ENDED && !state.pauseVisible,
                        onCellTap = onCellTap
                    )
                }
            }

            Spacer(modifier = Modifier.height(104.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            ControlBar(
                state = state,
                onRoll = onRoll,
                onScout = onScout,
                onHalt = onHalt
            )
        }

        if (state.pauseVisible) {
            PauseDialog(
                switchesLeft = state.switchesLeft,
                wrecks = state.wrecks,
                onResume = onResume,
                onRestart = onRestart,
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun ControlBar(
    state: GameUiState,
    onRoll: () -> Unit,
    onScout: () -> Unit,
    onHalt: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, shape, clip = false)
            .background(SurfaceCard.copy(alpha = 0.95f), shape)
            .border(1.dp, AccentGold.copy(alpha = 0.20f), shape)
            .padding(14.dp)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            SecondaryButton(
                text = stringResource(R.string.scout),
                onClick = onScout,
                enabled = state.scoutLeft > 0 && state.phase != GamePhase.ENDED,
                height = 54.dp,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.scoutLeft > 0) {
                Text(
                    text = stringResource(R.string.scout_badge, state.scoutLeft),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.W800,
                    color = BackgroundDeep,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 4.dp)
                        .background(AccentGold, RoundedCornerShape(5.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
        SecondaryButton(
            text = stringResource(R.string.halt),
            onClick = onHalt,
            enabled = state.phase == GamePhase.ROLLING && state.switchesLeft > 0,
            height = 54.dp,
            modifier = Modifier.weight(1f)
        )
        PrimaryButton(
            text = stringResource(R.string.roll),
            onClick = onRoll,
            enabled = state.phase == GamePhase.PLANNING && state.ready,
            height = 60.dp,
            fontSize = 18,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun statusText(state: GameUiState): String = when {
    state.phase == GamePhase.PLANNING -> stringResource(R.string.game_hint)
    state.status == GameStatus.WRECK -> stringResource(R.string.status_wreck, state.statusLane)
    state.status == GameStatus.CLEAN_FLOW -> stringResource(R.string.status_clean)
    state.status == GameStatus.HELD -> stringResource(R.string.status_held)
    else -> stringResource(R.string.status_running)
}
