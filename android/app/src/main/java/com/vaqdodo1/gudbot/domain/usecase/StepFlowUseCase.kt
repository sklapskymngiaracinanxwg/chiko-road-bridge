package com.vaqdodo1.gudbot.domain.usecase

import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.domain.model.BridgeState
import com.vaqdodo1.gudbot.domain.model.Cart
import com.vaqdodo1.gudbot.domain.model.CartStatus
import com.vaqdodo1.gudbot.domain.model.CellKind
import com.vaqdodo1.gudbot.domain.model.FlowState
import com.vaqdodo1.gudbot.domain.model.TrackCell

class StepFlowUseCase {

    fun step(state: FlowState, haltCartId: Int): FlowState {
        val rows = state.cells.size
        val cols = if (rows == 0) 0 else state.cells[0].size
        if (rows == 0 || cols == 0) return state

        var active = state.carts
        var wrecks = state.wrecks
        var safe = state.safeCarts
        var lost = state.lostCarts
        var streak = state.cleanStreak
        var refunds = state.refunds
        var lastLane = state.lastWreckLane

        for (sub in 0 until 2) {
            if (active.isEmpty()) break
            val movers = active.filter { it.id != haltCartId && (sub == 0 || it.express) }
            if (movers.isEmpty()) continue
            val moverIds = movers.map { it.id }.toHashSet()

            val wrecked = HashSet<Int>()
            val targets = HashMap<Int, Int>()
            val occupancy = HashMap<Int, MutableList<Int>>()

            for (cart in active) {
                if (moverIds.contains(cart.id)) continue
                occupancy.getOrPut(cart.row * 100 + cart.col) { mutableListOf() }.add(cart.id)
            }

            for (cart in movers) {
                val cell = state.cells[cart.row][cart.col]
                val nextCol = if (cell.kind == CellKind.BRIDGE && cell.bridge == BridgeState.RAISED) {
                    cart.col + cell.kick.delta
                } else {
                    cart.col
                }
                val nextRow = cart.row + 1
                if (nextCol < 0 || nextCol >= cols || nextRow >= rows) {
                    wrecked.add(cart.id)
                    wrecks += 1
                    streak = 0
                    lastLane = cart.col + 1
                    continue
                }
                if (nextRow < rows - 1) {
                    val target = state.cells[nextRow][nextCol]
                    if (target.kind == CellKind.BLOCK || target.kind == CellKind.EMPTY) {
                        wrecked.add(cart.id)
                        wrecks += 1
                        streak = 0
                        lastLane = nextCol + 1
                        continue
                    }
                }
                targets[cart.id] = nextRow * 100 + nextCol
                if (nextRow < rows - 1) {
                    occupancy.getOrPut(nextRow * 100 + nextCol) { mutableListOf() }.add(cart.id)
                }
            }

            for (entry in occupancy) {
                val ids = entry.value.filter { !wrecked.contains(it) }
                if (ids.size > 1) {
                    wrecks += 1
                    streak = 0
                    lastLane = entry.key % 100 + 1
                    ids.forEach { wrecked.add(it) }
                }
            }

            val survivors = mutableListOf<Cart>()
            for (cart in active) {
                if (wrecked.contains(cart.id)) continue
                val packed = targets[cart.id]
                if (packed == null) {
                    survivors.add(cart)
                    continue
                }
                val row = packed / 100
                val col = packed % 100
                if (row >= rows - 1) {
                    val barn = state.cells[rows - 1][col]
                    if (barn.kind == CellKind.BARN && barn.barnColor == cart.colorIndex) {
                        safe += 1
                        streak += 1
                        if (streak >= GameConfig.CLEAN_FLOW_STREAK) {
                            refunds += 1
                            streak = 0
                        }
                    } else {
                        lost += 1
                        streak = 0
                    }
                    continue
                }
                survivors.add(cart.copy(row = row, col = col))
            }
            active = survivors
        }

        return state.copy(
            carts = active,
            tickIndex = state.tickIndex + 1,
            safeCarts = safe,
            lostCarts = lost,
            wrecks = wrecks,
            cleanStreak = streak,
            refunds = refunds,
            lastWreckLane = lastLane
        )
    }

    fun spawn(state: FlowState): FlowState {
        if (state.queue.isEmpty()) return state
        if (state.tickIndex % GameConfig.SPAWN_EVERY_TICKS != 0) return state
        val head = state.queue.first()
        val blocked = state.carts.any { it.row == GameConfig.GATE_ROW && it.col == head.gateCol }
        if (blocked) return state
        val released = head.copy(
            row = GameConfig.GATE_ROW,
            col = head.gateCol,
            status = CartStatus.ROLLING
        )
        return state.copy(
            carts = state.carts + released,
            queue = state.queue.drop(1)
        )
    }

    fun advance(state: FlowState, haltCartId: Int): FlowState = spawn(step(state, haltCartId))

    fun toggleBridge(cell: TrackCell): TrackCell = cell.copy(
        bridge = if (cell.bridge == BridgeState.RAISED) BridgeState.LOWERED else BridgeState.RAISED
    )
}
