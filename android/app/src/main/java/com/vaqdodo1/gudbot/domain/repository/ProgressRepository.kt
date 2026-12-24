package com.vaqdodo1.gudbot.domain.repository

import com.vaqdodo1.gudbot.domain.model.Progress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val state: StateFlow<Progress>
    fun current(): Progress
    fun saveRound(schemeIndex: Int, stars: Int, flowPoints: Int, won: Boolean): Boolean
    fun markTutorialSeen()
    fun reset()
}
