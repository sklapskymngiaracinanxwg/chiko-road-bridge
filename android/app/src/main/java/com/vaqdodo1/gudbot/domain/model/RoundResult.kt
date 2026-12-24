package com.vaqdodo1.gudbot.domain.model

enum class RoundOutcome { FLOW_SECURED, THREE_WRECKS, OUT_OF_SWITCHES, FLOW_BROKEN }

data class RoundResult(
    val outcome: RoundOutcome,
    val schemeIndex: Int,
    val safeCarts: Int,
    val totalCarts: Int,
    val wrecks: Int,
    val switchesLeft: Int,
    val flowPoints: Int,
    val stars: Int,
    val lastWreckLane: Int,
    val newBest: Boolean
) {
    val won: Boolean
        get() = outcome == RoundOutcome.FLOW_SECURED
}
