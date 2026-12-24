package com.vaqdodo1.gudbot.core.di

import android.content.Context
import com.vaqdodo1.gudbot.data.local.PreferencesStorage
import com.vaqdodo1.gudbot.data.repository.ProgressRepositoryImpl
import com.vaqdodo1.gudbot.data.repository.SettingsRepositoryImpl
import com.vaqdodo1.gudbot.domain.usecase.GenerateSchemeUseCase
import com.vaqdodo1.gudbot.domain.usecase.ScoreRoundUseCase
import com.vaqdodo1.gudbot.domain.usecase.StepFlowUseCase

object ServiceLocator {

    private var factoryRef: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factoryRef != null) return
        val storage = PreferencesStorage(context.applicationContext)
        val stepper = StepFlowUseCase()
        factoryRef = AppViewModelFactory(
            progress = ProgressRepositoryImpl(storage),
            settings = SettingsRepositoryImpl(storage),
            generator = GenerateSchemeUseCase(stepper),
            stepper = stepper,
            scorer = ScoreRoundUseCase()
        )
    }

    val factory: AppViewModelFactory
        get() = factoryRef ?: throw IllegalStateException(NOT_READY)

    private const val NOT_READY = "ServiceLocator.init must run before the first screen"
}
