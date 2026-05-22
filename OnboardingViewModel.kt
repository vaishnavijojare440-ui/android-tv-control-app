package com.antigravity.os.remote.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the onboarding flow.
 *
 * Tracks onboarding completion status. Once the user taps
 * "Get Started," navigation to the discovery screen is triggered.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {

    private val _navigateToDiscovery = MutableStateFlow(false)
    val navigateToDiscovery: StateFlow<Boolean> = _navigateToDiscovery.asStateFlow()

    fun onGetStarted() {
        _navigateToDiscovery.value = true
    }

    fun onNavigationConsumed() {
        _navigateToDiscovery.value = false
    }
}