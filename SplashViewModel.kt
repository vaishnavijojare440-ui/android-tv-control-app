package com.antigravity.os.remote.ui.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the animated splash screen.
 *
 * Manages the splash animation completion event.
 * After a cinematic delay, triggers navigation to onboarding.
 */
@HiltViewModel
class SplashViewModel @Inject constructor() : ViewModel() {

    private val _navigateToOnboarding = MutableStateFlow(false)
    val navigateToOnboarding: StateFlow<Boolean> = _navigateToOnboarding.asStateFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MS)
            _navigateToOnboarding.value = true
        }
    }

    fun onSplashComplete() {
        // Reset navigation flag after consumed
        _navigateToOnboarding.value = false
    }

    companion object {
        private const val SPLASH_DURATION_MS = 3000L
    }
}