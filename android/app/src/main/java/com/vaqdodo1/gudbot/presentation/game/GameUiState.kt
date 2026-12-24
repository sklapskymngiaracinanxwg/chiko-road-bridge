package com.vaqdodo1.gudbot.presentation.game

import com.vaqdodo1.gudbot.domain.model.Cart
import com.vaqdodo1.gudbot.domain.model.Ghost
import com.vaqdodo1.gudbot.domain.model.RoundResult
import com.vaqdodo1.gudbot.domain.model.TrackCell

enum class GamePhase { PLANNING, ROLLING, ENDED }

enum class GameStatus { HINT, RUNNING, WRECK, CLEAN_FLOW, HELD }

data class GameUiState(
    val ready: Boolean = false,
    val schemeIndex: Int = 0,
    val phase: GamePhase = GamePhase.PLANNING,
    val cells: List<List<TrackCell>> = emptyList(),
    val carts: List<Cart> = emptyList(),
    val queue: List<Cart> = emptyList(),
    val ghosts: List<Ghost> = emptyList(),
    val switchesLeft: Int = 0,
    val switchBudget: Int = 0,
    val wrecks: Int = 0,
    val safeCarts: Int = 0,
    val totalCarts: Int = 0,
    val scoutLeft: Int = 0,
    val status: GameStatus = GameStatus.HINT,
    val statusLane: Int = 0,
    val routeMarkers: Boolean = true,
    val tickMs: Long = 500L,
    val pauseVisible: Boolean = false
)

sealed interface GameEvent {
    data class RoundFinished(val result: RoundResult) : GameEvent
}
