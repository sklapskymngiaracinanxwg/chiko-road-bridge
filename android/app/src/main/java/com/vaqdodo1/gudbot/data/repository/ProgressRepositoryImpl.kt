package com.vaqdodo1.gudbot.data.repository

import com.vaqdodo1.gudbot.core.config.GameConfig
import com.vaqdodo1.gudbot.data.local.PreferencesStorage
import com.vaqdodo1.gudbot.domain.model.Progress
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(
    private val storage: PreferencesStorage
) : ProgressRepository {

    private val _state = MutableStateFlow(load())
    override val state: StateFlow<Progress> = _state.asStateFlow()

    override fun current(): Progress = _state.value

    override fun saveRound(
        schemeIndex: Int,
        stars: Int,
        flowPoints: Int,
        won: Boolean
    ): Boolean {
        val snapshot = _state.value
        val newBest = flowPoints > snapshot.bestFlow
        val updatedStars = snapshot.stars.toMutableList()
        if (schemeIndex in updatedStars.indices && stars > updatedStars[schemeIndex]) {
            updatedStars[schemeIndex] = stars
        }
        val unlocked = if (won) {
            maxOf(snapshot.unlockedScheme, (schemeIndex + 2).coerceAtMost(GameConfig.SCHEME_COUNT))
        } else {
            snapshot.unlockedScheme
        }
        val updated = snapshot.copy(
            bestFlow = if (newBest) flowPoints else snapshot.bestFlow,
            unlockedScheme = unlocked,
            stars = updatedStars.toList()
        )
        persist(updated)
        _state.value = updated
        return newBest
    }

    override fun markTutorialSeen() {
        if (_state.value.tutorialSeen) return
        val updated = _state.value.copy(tutorialSeen = true)
        storage.writeBoolean(PreferencesStorage.KEY_TUTORIAL_SEEN, true)
        _state.value = updated
    }

    override fun reset() {
        val fresh = Progress(
            bestFlow = 0,
            unlockedScheme = 1,
            stars = List(GameConfig.SCHEME_COUNT) { 0 },
            tutorialSeen = _state.value.tutorialSeen
        )
        persist(fresh)
        _state.value = fresh
    }

    private fun persist(progress: Progress) {
        storage.writeInt(PreferencesStorage.KEY_BEST_FLOW, progress.bestFlow)
        storage.writeInt(PreferencesStorage.KEY_UNLOCKED, progress.unlockedScheme)
        storage.writeString(PreferencesStorage.KEY_STARS, progress.stars.joinToString(SEPARATOR))
        storage.writeBoolean(PreferencesStorage.KEY_TUTORIAL_SEEN, progress.tutorialSeen)
    }

    private fun load(): Progress {
        val raw = storage.readString(PreferencesStorage.KEY_STARS, "")
        val parsed = raw.split(SEPARATOR).mapNotNull { it.trim().toIntOrNull() }
        val stars = List(GameConfig.SCHEME_COUNT) { index ->
            parsed.getOrElse(index) { 0 }.coerceIn(0, GameConfig.STARS_PER_SCHEME)
        }
        return Progress(
            bestFlow = storage.readInt(PreferencesStorage.KEY_BEST_FLOW, 0),
            unlockedScheme = storage.readInt(PreferencesStorage.KEY_UNLOCKED, 1)
                .coerceIn(1, GameConfig.SCHEME_COUNT),
            stars = stars,
            tutorialSeen = storage.readBoolean(PreferencesStorage.KEY_TUTORIAL_SEEN, false)
        )
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
