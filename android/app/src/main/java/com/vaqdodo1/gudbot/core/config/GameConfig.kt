package com.vaqdodo1.gudbot.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val AUTO_RELEASE_MS = 45000L
    const val END_HOLD_MS = 700L
    const val SCOUT_SHOW_MS = 2000L
    const val RESET_CONFIRM_MS = 3000L

    const val GRID_COLS = 5
    const val GRID_ROWS = 8
    const val GATE_ROW = 0
    const val BARN_ROW = 7

    const val MAX_WRECKS = 3
    const val SPAWN_EVERY_TICKS = 2
    const val SCOUT_USES = 3
    const val SCOUT_HORIZON_TICKS = 3
    const val HALT_COST = 1
    const val CLEAN_FLOW_STREAK = 3
    const val SCHEME_COUNT = 8
    const val STARS_PER_SCHEME = 3

    const val GEN_MAX_ATTEMPTS = 20
    const val SEED_A = 7919
    const val SEED_B = 104729

    const val POINTS_PER_SAFE = 100
    const val POINTS_PER_SWITCH = 25
    const val POINTS_CLEAN_BONUS = 300
    const val POINTS_MARKERS_OFF = 150
    const val THREE_STAR_RESERVE = 0.30
}
