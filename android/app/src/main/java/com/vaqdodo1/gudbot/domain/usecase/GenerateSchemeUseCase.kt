package com.vaqdodo1.gudbot.domain.usecase

import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.domain.model.BridgeState
import com.vaqdodo1.gudbot.domain.model.Cart
import com.vaqdodo1.gudbot.domain.model.CartStatus
import com.vaqdodo1.gudbot.domain.model.CellKind
import com.vaqdodo1.gudbot.domain.model.FlowState
import com.vaqdodo1.gudbot.domain.model.KickDir
import com.vaqdodo1.gudbot.domain.model.Scheme
import com.vaqdodo1.gudbot.domain.model.SchemeLayout
import com.vaqdodo1.gudbot.domain.model.TrackCell
import kotlin.random.Random

class GenerateSchemeUseCase(private val stepper: StepFlowUseCase) {

    fun generate(scheme: Scheme, attempt: Int): SchemeLayout {
        val baseSeed = (scheme.index.toLong() * GameConfig.SEED_A) xor
            (attempt.toLong() * GameConfig.SEED_B)
        for (round in 0 until GameConfig.GEN_MAX_ATTEMPTS) {
            val candidate = build(scheme, Random(baseSeed + round * 31L))
            if (candidate != null) return candidate
        }
        return fallback(scheme)
    }

    fun emptyState(layout: SchemeLayout): FlowState = FlowState(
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

    private fun build(scheme: Scheme, rnd: Random): SchemeLayout? {
        val cols = GameConfig.GRID_COLS
        val rows = GameConfig.GRID_ROWS
        val colours = scheme.colourCount.coerceIn(1, 4)
        val lastTrackRow = rows - 2

        val cells = Array(rows) { r ->
            Array(cols) { c ->
                when (r) {
                    0 -> TrackCell(CellKind.GATE)
                    rows - 1 -> TrackCell(CellKind.BARN, barnColor = 0)
                    else -> TrackCell(CellKind.RAIL)
                }
            }
        }

        val slots = mutableListOf<Int>()
        for (r in 1..lastTrackRow) {
            for (c in 0 until cols) slots.add(r * 100 + c)
        }
        slots.shuffle(rnd)

        var placed = 0
        for (packed in slots) {
            if (placed >= scheme.bridgeCount) break
            val r = packed / 100
            val c = packed % 100
            val kick = when {
                c == 0 -> KickDir.RIGHT
                c == cols - 1 -> KickDir.LEFT
                else -> if (rnd.nextBoolean()) KickDir.LEFT else KickDir.RIGHT
            }
            val raised = rnd.nextInt(10) < 6
            cells[r][c] = TrackCell(
                CellKind.BRIDGE,
                if (raised) BridgeState.RAISED else BridgeState.LOWERED,
                kick
            )
            placed += 1
        }
        if (placed == 0) return null

        val pathCells = HashSet<Int>()
        val endColumn = IntArray(cols) { -1 }
        for (gate in 0 until cols) {
            var c = gate
            var inside = true
            val walked = mutableListOf<Int>()
            for (r in 1..lastTrackRow) {
                walked.add(r * 100 + c)
                val cell = cells[r][c]
                if (cell.kind == CellKind.BRIDGE && cell.bridge == BridgeState.RAISED) {
                    c += cell.kick.delta
                }
                if (c < 0 || c >= cols) {
                    inside = false
                    break
                }
            }
            if (!inside) continue
            endColumn[gate] = c
            pathCells.addAll(walked)
        }

        val usableGates = (0 until cols).filter { endColumn[it] >= 0 }
        if (usableGates.size < 3) return null

        val barnColours = IntArray(cols) { -1 }
        val reachable = usableGates.map { endColumn[it] }.distinct().shuffled(rnd)
        if (reachable.size < 2) return null
        for (entry in reachable.withIndex()) {
            barnColours[entry.value] = entry.index % colours
        }
        for (c in 0 until cols) {
            if (barnColours[c] < 0) barnColours[c] = rnd.nextInt(colours)
            cells[rows - 1][c] = TrackCell(CellKind.BARN, barnColor = barnColours[c])
        }

        for (r in 1..lastTrackRow) {
            for (c in 0 until cols) {
                if (pathCells.contains(r * 100 + c)) continue
                if (cells[r][c].kind == CellKind.BRIDGE) continue
                val roll = rnd.nextInt(10)
                cells[r][c] = when {
                    roll < 5 -> TrackCell(CellKind.BLOCK)
                    roll < 8 -> TrackCell(CellKind.RAIL)
                    else -> TrackCell(CellKind.EMPTY)
                }
            }
        }

        val gateOrder = usableGates.shuffled(rnd)
        val expressCount = scheme.expressCarts.coerceAtMost(scheme.cartCount - 1)
        val queue = mutableListOf<Cart>()
        for (i in 0 until scheme.cartCount) {
            val gate = gateOrder[i % gateOrder.size]
            queue.add(
                Cart(
                    id = i,
                    colorIndex = barnColours[endColumn[gate]],
                    row = GameConfig.GATE_ROW,
                    col = gate,
                    gateCol = gate,
                    express = i < expressCount,
                    status = CartStatus.QUEUED
                )
            )
        }

        val solved = cells.map { it.toList() }
        if (!isSolvable(solved, queue, scheme.cartCount)) return null

        val onPathBridges = pathCells
            .filter { cells[it / 100][it % 100].kind == CellKind.BRIDGE }
            .sorted()
        if (onPathBridges.isEmpty()) return null

        for (packed in onPathBridges) {
            if (!rnd.nextBoolean()) continue
            val r = packed / 100
            val c = packed % 100
            cells[r][c] = stepper.toggleBridge(cells[r][c])
        }
        var guard = onPathBridges.size + 2
        while (guard > 0) {
            val shipped = cells.map { it.toList() }
            val differs = onPathBridges.count {
                shipped[it / 100][it % 100].bridge != solved[it / 100][it % 100].bridge
            }
            if (differs > 0 && simulate(shipped, queue).safeCarts < scheme.cartCount) {
                return SchemeLayout(
                    cells = shipped,
                    queue = queue.toList(),
                    planToggles = differs
                )
            }
            val packed = onPathBridges[rnd.nextInt(onPathBridges.size)]
            val r = packed / 100
            val c = packed % 100
            cells[r][c] = stepper.toggleBridge(cells[r][c])
            guard -= 1
        }
        return null
    }

    private fun simulate(cells: List<List<TrackCell>>, queue: List<Cart>): FlowState {
        var sim = FlowState(
            cells = cells,
            carts = emptyList(),
            queue = queue,
            tickIndex = -1,
            safeCarts = 0,
            lostCarts = 0,
            wrecks = 0,
            cleanStreak = 0,
            refunds = 0,
            lastWreckLane = 0
        )
        var guard = 0
        while (!sim.resolvedAll && guard < 240) {
            sim = stepper.advance(sim, -1)
            guard += 1
        }
        return sim
    }

    private fun isSolvable(
        cells: List<List<TrackCell>>,
        queue: List<Cart>,
        cartCount: Int
    ): Boolean {
        val sim = simulate(cells, queue)
        return sim.resolvedAll && sim.wrecks == 0 && sim.lostCarts == 0 &&
            sim.safeCarts == cartCount
    }

    private fun fallback(scheme: Scheme): SchemeLayout {
        val cols = GameConfig.GRID_COLS
        val rows = GameConfig.GRID_ROWS
        val colours = scheme.colourCount.coerceIn(1, 4)
        val barnColours = IntArray(cols) { it % colours }
        val cells = Array(rows) { r ->
            Array(cols) { c ->
                when (r) {
                    0 -> TrackCell(CellKind.GATE)
                    rows - 1 -> TrackCell(CellKind.BARN, barnColor = barnColours[c])
                    else -> TrackCell(CellKind.RAIL)
                }
            }
        }
        cells[3][0] = TrackCell(CellKind.BRIDGE, BridgeState.RAISED, KickDir.RIGHT)
        var placed = 1
        var row = 1
        var col = 1
        while (placed < scheme.bridgeCount && row < rows - 1) {
            if (row != 3 || col != 0) {
                cells[row][col] = TrackCell(CellKind.BRIDGE, BridgeState.LOWERED, KickDir.RIGHT)
                placed += 1
            }
            col += 1
            if (col >= cols) {
                col = 0
                row += 1
            }
        }
        val queue = (0 until scheme.cartCount).map { i ->
            val gate = i % cols
            Cart(
                id = i,
                colorIndex = barnColours[gate],
                row = GameConfig.GATE_ROW,
                col = gate,
                gateCol = gate,
                express = false,
                status = CartStatus.QUEUED
            )
        }
        return SchemeLayout(
            cells = cells.map { it.toList() },
            queue = queue,
            planToggles = 1
        )
    }
}
