package com.vaqdodo1.gudbot.domain.model

enum class Tier { EASY, STEADY, HARD }

enum class FlowSpeed(val tickMs: Long) {
    CALM(650L),
    STANDARD(500L),
    RUSH(380L)
}

data class Scheme(
    val index: Int,
    val tier: Tier,
    val cartCount: Int,
    val colourCount: Int,
    val bridgeCount: Int,
    val slack: Int,
    val expressCarts: Int
)

data class SchemeLayout(
    val cells: List<List<TrackCell>>,
    val queue: List<Cart>,
    val planToggles: Int
)

data class FlowState(
    val cells: List<List<TrackCell>>,
    val carts: List<Cart>,
    val queue: List<Cart>,
    val tickIndex: Int,
    val safeCarts: Int,
    val lostCarts: Int,
    val wrecks: Int,
    val cleanStreak: Int,
    val refunds: Int,
    val lastWreckLane: Int
) {
    val resolvedAll: Boolean
        get() = carts.isEmpty() && queue.isEmpty()
}

data class Progress(
    val bestFlow: Int,
    val unlockedScheme: Int,
    val stars: List<Int>,
    val tutorialSeen: Boolean
) {
    val schemesCleared: Int
        get() = stars.count { it > 0 }

    val totalStars: Int
        get() = stars.sum()
}

data class GameSettings(
    val flowSpeed: FlowSpeed,
    val routeMarkers: Boolean
)
