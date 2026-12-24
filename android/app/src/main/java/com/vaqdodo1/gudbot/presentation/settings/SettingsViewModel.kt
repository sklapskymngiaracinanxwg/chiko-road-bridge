package com.vaqdodo1.gudbot.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.domain.model.FlowSpeed
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import com.vaqdodo1.gudbot.domain.repository.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val flowSpeed: FlowSpeed = FlowSpeed.STANDARD,
    val routeMarkers: Boolean = true,
    val confirmingReset: Boolean = false,
    val cleared: Boolean = false
)

class SettingsViewModel(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            flowSpeed = settings.current().flowSpeed,
            routeMarkers = settings.current().routeMarkers
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private var confirmJob: Job? = null

    init {
        viewModelScope.launch {
            settings.state.collect { value ->
                _uiState.update {
                    it.copy(flowSpeed = value.flowSpeed, routeMarkers = value.routeMarkers)
                }
            }
        }
    }

    fun onFlowSpeed(speed: FlowSpeed) {
        settings.setFlowSpeed(speed)
    }

    fun onRouteMarkers(enabled: Boolean) {
        settings.setRouteMarkers(enabled)
    }

    fun onResetTapped() {
        if (_uiState.value.confirmingReset) {
            confirmJob?.cancel()
            progress.reset()
            _uiState.update { it.copy(confirmingReset = false, cleared = true) }
            return
        }
        _uiState.update { it.copy(confirmingReset = true, cleared = false) }
        confirmJob?.cancel()
        confirmJob = viewModelScope.launch {
            delay(GameConfig.RESET_CONFIRM_MS)
            _uiState.update { it.copy(confirmingReset = false) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        confirmJob?.cancel()
    }
}
