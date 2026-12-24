package com.vaqdodo1.gudbot.core.navigation

import com.vaqdodo1.gudbot.domain.model.RoundResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object LevelSelect : Screen
    data object Tutorial : Screen
    data object Settings : Screen
    data class Game(val schemeIndex: Int, val runId: Int) : Screen
    data class GameOver(val result: RoundResult) : Screen
}
