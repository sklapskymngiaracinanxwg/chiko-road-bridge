package com.vaqdodo1.gudbot.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.domain.model.Progress
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<MenuUiState> = progress.state
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = toUiState(progress.current())
        )

    private fun toUiState(value: Progress): MenuUiState = MenuUiState(
        bestFlow = value.bestFlow,
        schemesCleared = value.schemesCleared,
        nextSchemeIndex = (value.unlockedScheme - 1).coerceIn(0, GameConfig.SCHEME_COUNT - 1),
        tutorialSeen = value.tutorialSeen
    )
}
