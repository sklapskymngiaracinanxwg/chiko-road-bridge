package com.vaqdodo1.gudbot.data.repository

import com.vaqdodo1.gudbot.data.local.PreferencesStorage
import com.vaqdodo1.gudbot.domain.model.FlowSpeed
import com.vaqdodo1.gudbot.domain.model.GameSettings
import com.vaqdodo1.gudbot.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val storage: PreferencesStorage
) : SettingsRepository {

    private val _state = MutableStateFlow(load())
    override val state: StateFlow<GameSettings> = _state.asStateFlow()

    override fun current(): GameSettings = _state.value

    override fun setFlowSpeed(speed: FlowSpeed) {
        if (_state.value.flowSpeed == speed) return
        storage.writeInt(PreferencesStorage.KEY_FLOW_SPEED, speed.ordinal)
        _state.value = _state.value.copy(flowSpeed = speed)
    }

    override fun setRouteMarkers(enabled: Boolean) {
        if (_state.value.routeMarkers == enabled) return
        storage.writeBoolean(PreferencesStorage.KEY_ROUTE_MARKERS, enabled)
        _state.value = _state.value.copy(routeMarkers = enabled)
    }

    private fun load(): GameSettings {
        val speedOrdinal = storage.readInt(
            PreferencesStorage.KEY_FLOW_SPEED,
            FlowSpeed.STANDARD.ordinal
        )
        val speed = FlowSpeed.entries.getOrElse(speedOrdinal) { FlowSpeed.STANDARD }
        return GameSettings(
            flowSpeed = speed,
            routeMarkers = storage.readBoolean(PreferencesStorage.KEY_ROUTE_MARKERS, true)
        )
    }
}
