package com.vaqdodo1.gudbot.presentation.menu

data class MenuUiState(
    val bestFlow: Int = 0,
    val schemesCleared: Int = 0,
    val nextSchemeIndex: Int = 0,
    val tutorialSeen: Boolean = false
)
