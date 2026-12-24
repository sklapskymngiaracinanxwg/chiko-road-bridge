package com.vaqdodo1.gudbot.presentation.app

import androidx.lifecycle.ViewModel
import com.vaqdodo1.gudbot.core.navigation.Screen
import com.vaqdodo1.gudbot.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = mutableListOf<Screen>()
    private var runCounter = 0

    fun onSplashFinished() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun open(destination: Screen) {
        backStack.add(_screen.value)
        _screen.value = destination
    }

    fun openRound(schemeIndex: Int) {
        runCounter += 1
        open(Screen.Game(schemeIndex, runCounter))
    }

    fun repeatRound(schemeIndex: Int) {
        runCounter += 1
        _screen.value = Screen.Game(schemeIndex, runCounter)
    }

    fun finishRound(result: RoundResult) {
        _screen.value = Screen.GameOver(result)
    }

    fun toMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
