package com.vaqdodo1.gudbot.presentation.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vaqdodo1.gudbot.core.di.ServiceLocator
import com.vaqdodo1.gudbot.core.navigation.Screen
import com.vaqdodo1.gudbot.core.theme.BackgroundDeep
import com.vaqdodo1.gudbot.presentation.game.GameScreen
import com.vaqdodo1.gudbot.presentation.gameover.GameOverScreen
import com.vaqdodo1.gudbot.presentation.levels.LevelSelectPanel
import com.vaqdodo1.gudbot.presentation.menu.MenuScreen
import com.vaqdodo1.gudbot.presentation.settings.SettingsPanel
import com.vaqdodo1.gudbot.presentation.splash.SplashScreen
import com.vaqdodo1.gudbot.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            findActivity(context)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDeep)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = { fadeIn(tween(280)) togetherWith fadeOut(tween(220)) },
            label = ROOT_LABEL
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = appViewModel::onSplashFinished
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = appViewModel::openRound,
                    onLevels = { appViewModel.open(Screen.LevelSelect) },
                    onTutorial = { appViewModel.open(Screen.Tutorial) },
                    onSettings = { appViewModel.open(Screen.Settings) }
                )

                is Screen.LevelSelect -> LevelSelectPanel(
                    onScheme = appViewModel::openRound,
                    onMenu = appViewModel::toMenu
                )

                is Screen.Tutorial -> TutorialPanel(
                    onMenu = appViewModel::toMenu
                )

                is Screen.Settings -> SettingsPanel(
                    onMenu = appViewModel::toMenu
                )

                is Screen.Game -> GameScreen(
                    schemeIndex = current.schemeIndex,
                    runId = current.runId,
                    onRoundFinished = appViewModel::finishRound,
                    onMenu = appViewModel::toMenu
                )

                is Screen.GameOver -> GameOverScreen(
                    result = current.result,
                    onPlayAgain = { appViewModel.repeatRound(current.result.schemeIndex) },
                    onNextScheme = { appViewModel.repeatRound(current.result.schemeIndex + 1) },
                    onMenu = appViewModel::toMenu
                )
            }
        }
    }
}

private fun findActivity(context: Context): Activity? {
    var cursor: Context? = context
    while (cursor is ContextWrapper) {
        if (cursor is Activity) return cursor
        cursor = cursor.baseContext
    }
    return null
}

private const val ROOT_LABEL = "app-root"
