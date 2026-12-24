package com.vaqdodo1.gudbot.domain.repository

import com.vaqdodo1.gudbot.domain.model.FlowSpeed
import com.vaqdodo1.gudbot.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val state: StateFlow<GameSettings>
    fun current(): GameSettings
    fun setFlowSpeed(speed: FlowSpeed)
    fun setRouteMarkers(enabled: Boolean)
}
