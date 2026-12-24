package com.vaqdodo1.gudbot.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vaqdodo1.gudbot.domain.repository.ProgressRepository
import com.vaqdodo1.gudbot.domain.repository.SettingsRepository
import com.vaqdodo1.gudbot.domain.usecase.GenerateSchemeUseCase
import com.vaqdodo1.gudbot.domain.usecase.ScoreRoundUseCase
import com.vaqdodo1.gudbot.domain.usecase.StepFlowUseCase
import com.vaqdodo1.gudbot.presentation.app.AppViewModel
import com.vaqdodo1.gudbot.presentation.game.GameViewModel
import com.vaqdodo1.gudbot.presentation.gameover.GameOverViewModel
import com.vaqdodo1.gudbot.presentation.levels.LevelSelectViewModel
import com.vaqdodo1.gudbot.presentation.menu.MenuViewModel
import com.vaqdodo1.gudbot.presentation.settings.SettingsViewModel
import com.vaqdodo1.gudbot.presentation.splash.SplashViewModel
import com.vaqdodo1.gudbot.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val settings: SettingsRepository,
    private val generator: GenerateSchemeUseCase,
    private val stepper: StepFlowUseCase,
    private val scorer: ScoreRoundUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progress)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(progress, settings, generator, stepper, scorer)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(progress)
            modelClass.isAssignableFrom(LevelSelectViewModel::class.java) ->
                LevelSelectViewModel(progress)
            modelClass.isAssignableFrom(TutorialViewModel::class.java) ->
                TutorialViewModel(progress, stepper)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(progress, settings)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
