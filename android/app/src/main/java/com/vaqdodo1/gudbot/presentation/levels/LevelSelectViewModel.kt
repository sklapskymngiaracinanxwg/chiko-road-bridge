package com.vaqdodo1.gudbot.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.data.sample.SampleData
import com.vaqdodo1.gudbot.domain.model.Progress
import com.vaqdodo1.gudbot.domain.model.Scheme
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LevelSelectUiState(
    val schemes: List<Scheme> = emptyList(),
    val stars: List<Int> = emptyList(),
    val unlockedScheme: Int = 1,
    val totalStars: Int = 0,
    val maxStars: Int = GameConfig.SCHEME_COUNT * GameConfig.STARS_PER_SCHEME
)

class LevelSelectViewModel(
    private val progress: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<LevelSelectUiState> = progress.state
        .map { toUiState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = toUiState(progress.current())
        )

    private fun toUiState(value: Progress): LevelSelectUiState = LevelSelectUiState(
        schemes = SampleData.schemes,
        stars = value.stars,
        unlockedScheme = value.unlockedScheme,
        totalStars = value.totalStars
    )
}
