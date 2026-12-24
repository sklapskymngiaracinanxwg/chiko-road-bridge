package com.vaqdodo1.gudbot.presentation.tutorial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaqdodo1.gudbot.data.sample.SampleData
import com.vaqdodo1.gudbot.domain.model.Cart
import com.vaqdodo1.gudbot.domain.model.CellKind
import com.vaqdodo1.gudbot.domain.model.FlowState
import com.vaqdodo1.gudbot.domain.model.TrackCell
import com.vaqdodo1.gudbot.domain.model.withCell
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import com.vaqdodo1.gudbot.domain.usecase.StepFlowUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class TutorialUiState(
    val step: Int = 0,
    val cells: List<List<TrackCell>> = emptyList(),
    val carts: List<Cart> = emptyList(),
    val queue: List<Cart> = emptyList(),
    val bridgeToggled: Boolean = false,
    val running: Boolean = false,
    val wrecks: Int = 0,
    val delivered: Boolean = false
) {
    val canAdvance: Boolean
        get() = step != 1 || bridgeToggled
}

class TutorialViewModel(
    private val progress: ProgressRepository,
    private val stepper: StepFlowUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutorialUiState())
    val uiState: StateFlow<TutorialUiState> = _uiState.asStateFlow()

    private var demo: FlowState? = null
    private var loopJob: Job? = null

    init {
        loadStep(0)
    }

    private fun loadStep(step: Int) {
        loopJob?.cancel()
        val layout = SampleData.demoLayout(step)
        demo = FlowState(
            cells = layout.cells,
            carts = emptyList(),
            queue = layout.queue,
            tickIndex = -1,
            safeCarts = 0,
            lostCarts = 0,
            wrecks = 0,
            cleanStreak = 0,
            refunds = 0,
            lastWreckLane = 0
        )
        _uiState.value = TutorialUiState(
            step = step,
            cells = layout.cells,
            carts = emptyList(),
            queue = layout.queue
        )
    }

    fun onCellTap(row: Int, col: Int) {
        val current = demo ?: return
        if (row != SampleData.DEMO_BRIDGE_ROW || col != SampleData.DEMO_BRIDGE_COL) return
        val cell = current.cells[row][col]
        if (cell.kind != CellKind.BRIDGE) return
        val rider = current.carts.firstOrNull { it.row == row && it.col == col }
        val carts = if (rider == null) current.carts else current.carts.filter { it.id != rider.id }
        val wrecks = if (rider == null) current.wrecks else current.wrecks + 1
        val updated = current.copy(
            cells = current.cells.withCell(row, col, stepper.toggleBridge(cell)),
            carts = carts,
            wrecks = wrecks
        )
        demo = updated
        _uiState.update {
            it.copy(
                cells = updated.cells,
                carts = updated.carts,
                wrecks = updated.wrecks,
                bridgeToggled = true
            )
        }
    }

    fun onRoll() {
        if (_uiState.value.running) return
        loopJob?.cancel()
        _uiState.update { it.copy(running = true) }
        loopJob = viewModelScope.launch {
            var guard = 0
            while (isActive && guard < 14) {
                delay(DEMO_TICK_MS)
                val current = demo ?: break
                if (_uiState.value.step == 2) {
                    val rider = current.carts.firstOrNull {
                        it.row == SampleData.DEMO_BRIDGE_ROW && it.col == SampleData.DEMO_BRIDGE_COL
                    }
                    if (rider != null) {
                        val wrecked = current.copy(
                            cells = current.cells.withCell(
                                SampleData.DEMO_BRIDGE_ROW,
                                SampleData.DEMO_BRIDGE_COL,
                                stepper.toggleBridge(
                                    current.cells[SampleData.DEMO_BRIDGE_ROW][SampleData.DEMO_BRIDGE_COL]
                                )
                            ),
                            carts = current.carts.filter { it.id != rider.id },
                            wrecks = current.wrecks + 1
                        )
                        demo = wrecked
                        _uiState.update {
                            it.copy(
                                cells = wrecked.cells,
                                carts = wrecked.carts,
                                wrecks = wrecked.wrecks
                            )
                        }
                        break
                    }
                }
                val next = stepper.advance(current, -1)
                demo = next
                _uiState.update {
                    it.copy(
                        cells = next.cells,
                        carts = next.carts,
                        queue = next.queue,
                        wrecks = next.wrecks,
                        delivered = next.safeCarts > 0
                    )
                }
                if (next.resolvedAll) break
                guard += 1
            }
            _uiState.update { it.copy(running = false) }
        }
    }

    fun onNext() {
        val state = _uiState.value
        if (!state.canAdvance || state.step >= LAST_STEP) return
        loadStep(state.step + 1)
    }

    fun onDone() {
        loopJob?.cancel()
        progress.markTutorialSeen()
    }

    override fun onCleared() {
        super.onCleared()
        loopJob?.cancel()
    }

    private companion object {
        const val DEMO_TICK_MS = 560L
        const val LAST_STEP = 2
    }
}
