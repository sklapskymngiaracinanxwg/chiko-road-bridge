package com.vaqdodo1.gudbot.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaqdodo1.gudbot.domain.model.Progress
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class GameOverUiState(
    val unlockedScheme: Int = 1,
    val bestFlow: Int = 0
)

class GameOverViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<GameOverUiState> = progress.state
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = toUiState(progress.current())
        )

    private fun toUiState(value: Progress): GameOverUiState = GameOverUiState(
        unlockedScheme = value.unlockedScheme,
        bestFlow = value.bestFlow
    )
}
