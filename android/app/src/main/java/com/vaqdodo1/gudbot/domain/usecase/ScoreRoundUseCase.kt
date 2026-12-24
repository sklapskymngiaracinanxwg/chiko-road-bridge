package com.vaqdodo1.gudbot.domain.usecase

import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.domain.model.FlowSpeed
import com.vaqdodo1.gudbot.domain.model.FlowState
import com.vaqdodo1.gudbot.domain.model.GameSettings
import com.vaqdodo1.gudbot.domain.model.RoundOutcome
import com.vaqdodo1.gudbot.domain.model.RoundResult
import kotlin.math.ceil

class ScoreRoundUseCase {

    fun score(
        outcome: RoundOutcome,
        schemeIndex: Int,
        state: FlowState,
        switchesLeft: Int,
        switchBudget: Int,
        totalCarts: Int,
        settings: GameSettings
    ): RoundResult {
        val reserve = switchesLeft.coerceAtLeast(0)
        var points = state.safeCarts * GameConfig.POINTS_PER_SAFE +
            reserve * GameConfig.POINTS_PER_SWITCH +
            if (state.wrecks == 0) GameConfig.POINTS_CLEAN_BONUS else 0
        if (settings.flowSpeed == FlowSpeed.RUSH) {
            points = points * 125 / 100
        }
        val won = outcome == RoundOutcome.FLOW_SECURED
        if (won && !settings.routeMarkers) {
            points += GameConfig.POINTS_MARKERS_OFF
        }
        val threeStarReserve = ceil(switchBudget * GameConfig.THREE_STAR_RESERVE).toInt()
        val stars = when {
            !won -> 0
            state.wrecks == 0 && reserve >= threeStarReserve -> 3
            state.wrecks <= 1 -> 2
            else -> 1
        }
        return RoundResult(
            outcome = outcome,
            schemeIndex = schemeIndex,
            safeCarts = state.safeCarts,
            totalCarts = totalCarts,
            wrecks = state.wrecks,
            switchesLeft = reserve,
            flowPoints = points,
            stars = stars,
            lastWreckLane = state.lastWreckLane,
            newBest = false
        )
    }
}
