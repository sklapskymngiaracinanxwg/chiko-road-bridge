package com.vaqdodo1.gudbot.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.data.sample.SampleData
import com.vaqdodo1.gudbot.domain.model.CellKind
import com.vaqdodo1.gudbot.domain.model.FlowState
import com.vaqdodo1.gudbot.domain.model.Ghost
import com.vaqdodo1.gudbot.domain.model.RoundOutcome
import com.vaqdodo1.gudbot.domain.model.Scheme
import com.vaqdodo1.gudbot.domain.model.withCell
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import com.vaqdodo1.gudbot.domain.repository.SettingsRepository
import com.vaqdodo1.gudbot.domain.usecase.GenerateSchemeUseCase
import com.vaqdodo1.gudbot.domain.usecase.ScoreRoundUseCase
import com.vaqdodo1.gudbot.domain.usecase.StepFlowUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val generator: GenerateSchemeUseCase,
    private val stepper: StepFlowUseCase,
    private val scorer: ScoreRoundUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = _events.receiveAsFlow()

    private var flow: FlowState? = null
    private var loopJob: Job? = null
    private var releaseJob: Job? = null
    private var scoutJob: Job? = null

    private var currentRun = Int.MIN_VALUE
    private var scheme: Scheme = SampleData.scheme(0)
    private var switchBudget = 0
    private var switchesLeft = 0
    private var scoutLeft = 0
    private var haltId = -1
    private var tickMs = 500L
    private var markers = true
    private var totalCarts = 0
    private var finished = false

    fun attach(schemeIndex: Int, runId: Int) {
        if (currentRun == runId) {
            if (_uiState.value.phase == GamePhase.ROLLING && loopJob?.isActive != true) {
                launchLoop()
            }
            return
        }
        currentRun = runId
        beginRound(schemeIndex, runId)
    }

    private fun beginRound(schemeIndex: Int, runId: Int) {
        cancelJobs()
        finished = false
        haltId = -1
        val config = settings.current()
        tickMs = config.flowSpeed.tickMs
        markers = config.routeMarkers
        scheme = SampleData.scheme(schemeIndex)
        val layout = generator.generate(scheme, runId)
        switchBudget = layout.planToggles + scheme.slack
        switchesLeft = switchBudget
        scoutLeft = GameConfig.SCOUT_USES
        totalCarts = layout.queue.size
        flow = generator.emptyState(layout)
        publish(GamePhase.PLANNING, GameStatus.HINT, 0, emptyList())
        armAutoRelease()
    }

    fun onRoll() {
        val state = _uiState.value
        if (!state.ready || state.phase != GamePhase.PLANNING || state.pauseVisible) return
        releaseJob?.cancel()
        if (switchesLeft <= 0) {
            endRound(RoundOutcome.OUT_OF_SWITCHES)
            return
        }
        publish(GamePhase.ROLLING, GameStatus.RUNNING, 0, emptyList())
        launchLoop()
    }

    fun onCellTap(row: Int, col: Int) {
        val state = _uiState.value
        val current = flow ?: return
        if (!state.ready || state.phase == GamePhase.ENDED || state.pauseVisible) return
        if (switchesLeft <= 0) return
        val target = nearestBridge(row, col) ?: return
        val cell = current.cells[target.first][target.second]
        val flipped = stepper.toggleBridge(cell)
        val rider = current.carts.firstOrNull {
            it.row == target.first && it.col == target.second
        }
        var wrecks = current.wrecks
        var carts = current.carts
        var lane = current.lastWreckLane
        var streak = current.cleanStreak
        if (rider != null) {
            wrecks += 1
            streak = 0
            lane = target.second + 1
            carts = carts.filter { it.id != rider.id }
        }
        switchesLeft -= 1
        val updated = current.copy(
            cells = current.cells.withCell(target.first, target.second, flipped),
            carts = carts,
            wrecks = wrecks,
            cleanStreak = streak,
            lastWreckLane = lane
        )
        flow = updated
        if (wrecks >= GameConfig.MAX_WRECKS) {
            publish(state.phase, GameStatus.WRECK, lane, emptyList())
            endRound(RoundOutcome.THREE_WRECKS)
            return
        }
        val status = if (rider != null) GameStatus.WRECK else state.status
        publish(state.phase, status, lane, emptyList())
        if (state.phase == GamePhase.PLANNING) armAutoRelease()
    }

    fun onScout() {
        val state = _uiState.value
        val current = flow ?: return
        if (!state.ready || state.phase == GamePhase.ENDED || scoutLeft <= 0) return
        scoutLeft -= 1
        var preview = current
        for (index in 0 until GameConfig.SCOUT_HORIZON_TICKS) {
            preview = stepper.advance(preview, -1)
        }
        val ghosts = preview.carts.map { Ghost(it.colorIndex, it.row, it.col) }
        publish(state.phase, state.status, state.statusLane, ghosts)
        scoutJob?.cancel()
        scoutJob = viewModelScope.launch {
            delay(GameConfig.SCOUT_SHOW_MS)
            val now = _uiState.value
            publish(now.phase, now.status, now.statusLane, emptyList())
        }
        if (state.phase == GamePhase.PLANNING) armAutoRelease()
    }

    fun onHalt() {
        val state = _uiState.value
        val current = flow ?: return
        if (state.phase != GamePhase.ROLLING || switchesLeft <= 0) return
        val lead = current.carts.maxByOrNull { it.row } ?: return
        haltId = lead.id
        switchesLeft -= GameConfig.HALT_COST
        publish(state.phase, GameStatus.HELD, state.statusLane, state.ghosts)
    }

    fun openPause() {
        if (_uiState.value.phase == GamePhase.ENDED) return
        loopJob?.cancel()
        releaseJob?.cancel()
        _uiState.update { it.copy(pauseVisible = true) }
    }

    fun closePause() {
        if (!_uiState.value.pauseVisible) return
        _uiState.update { it.copy(pauseVisible = false) }
        val state = _uiState.value
        if (state.phase == GamePhase.ROLLING) {
            launchLoop()
        } else if (state.phase == GamePhase.PLANNING) {
            armAutoRelease()
        }
    }

    fun restartRound() {
        val runId = currentRun
        _uiState.update { it.copy(pauseVisible = false) }
        currentRun = Int.MIN_VALUE
        attach(scheme.index, runId)
    }

    fun pause() {
        loopJob?.cancel()
        releaseJob?.cancel()
        scoutJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelJobs()
    }

    private fun launchLoop() {
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            while (isActive) {
                delay(tickMs)
                if (_uiState.value.pauseVisible) break
                tick()
                if (_uiState.value.phase != GamePhase.ROLLING) break
            }
        }
    }

    private fun tick() {
        val current = flow ?: return
        val next = stepper.advance(current, haltId)
        haltId = -1
        val gained = next.refunds - current.refunds
        if (gained > 0) switchesLeft += gained
        flow = next
        val status = when {
            next.wrecks > current.wrecks -> GameStatus.WRECK
            gained > 0 -> GameStatus.CLEAN_FLOW
            else -> GameStatus.RUNNING
        }
        publish(GamePhase.ROLLING, status, next.lastWreckLane, emptyList())
        if (next.wrecks >= GameConfig.MAX_WRECKS) {
            endRound(RoundOutcome.THREE_WRECKS)
            return
        }
        if (next.resolvedAll) {
            endRound(
                if (next.safeCarts == totalCarts) {
                    RoundOutcome.FLOW_SECURED
                } else {
                    RoundOutcome.FLOW_BROKEN
                }
            )
            return
        }
        if (switchesLeft <= 0) {
            endRound(RoundOutcome.OUT_OF_SWITCHES)
        }
    }

    private fun armAutoRelease() {
        releaseJob?.cancel()
        releaseJob = viewModelScope.launch {
            delay(GameConfig.AUTO_RELEASE_MS)
            if (_uiState.value.phase == GamePhase.PLANNING && !_uiState.value.pauseVisible) {
                onRoll()
            }
        }
    }

    private fun endRound(outcome: RoundOutcome) {
        if (finished) return
        finished = true
        cancelJobs()
        val current = flow ?: return
        val config = settings.current()
        val scored = scorer.score(
            outcome = outcome,
            schemeIndex = scheme.index,
            state = current,
            switchesLeft = switchesLeft,
            switchBudget = switchBudget,
            totalCarts = totalCarts,
            settings = config
        )
        val newBest = progress.saveRound(
            schemeIndex = scheme.index,
            stars = scored.stars,
            flowPoints = scored.flowPoints,
            won = outcome == RoundOutcome.FLOW_SECURED
        )
        val result = scored.copy(newBest = newBest)
        publish(GamePhase.ENDED, _uiState.value.status, _uiState.value.statusLane, emptyList())
        viewModelScope.launch {
            delay(GameConfig.END_HOLD_MS)
            _events.send(GameEvent.RoundFinished(result))
        }
    }

    private fun nearestBridge(row: Int, col: Int): Pair<Int, Int>? {
        val cells = flow?.cells ?: return null
        var best: Pair<Int, Int>? = null
        var bestDistance = Int.MAX_VALUE
        for (r in cells.indices) {
            for (c in cells[r].indices) {
                if (cells[r][c].kind != CellKind.BRIDGE) continue
                val distance = abs(r - row) + abs(c - col)
                if (distance < bestDistance) {
                    bestDistance = distance
                    best = r to c
                }
            }
        }
        return if (bestDistance <= 1) best else null
    }

    private fun cancelJobs() {
        loopJob?.cancel()
        releaseJob?.cancel()
        scoutJob?.cancel()
    }

    private fun publish(
        phase: GamePhase,
        status: GameStatus,
        lane: Int,
        ghosts: List<Ghost>
    ) {
        val current = flow ?: return
        _uiState.value = GameUiState(
            ready = true,
            schemeIndex = scheme.index,
            phase = phase,
            cells = current.cells,
            carts = current.carts,
            queue = current.queue,
            ghosts = ghosts,
            switchesLeft = switchesLeft.coerceAtLeast(0),
            switchBudget = switchBudget,
            wrecks = current.wrecks,
            safeCarts = current.safeCarts,
            totalCarts = totalCarts,
            scoutLeft = scoutLeft,
            status = status,
            statusLane = lane,
            routeMarkers = markers,
            tickMs = tickMs,
            pauseVisible = _uiState.value.pauseVisible
        )
    }
}