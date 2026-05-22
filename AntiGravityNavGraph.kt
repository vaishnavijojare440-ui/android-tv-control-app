package com.antigravity.os.remote.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.antigravity.os.remote.ui.screens.ai.AiAutomationScreen
import com.antigravity.os.remote.ui.screens.ai.AiAutomationViewModel
import com.antigravity.os.remote.ui.screens.discovery.DiscoveryScreen
import com.antigravity.os.remote.ui.screens.discovery.DiscoveryViewModel
import com.antigravity.os.remote.ui.screens.gesture.GestureControlScreen
import com.antigravity.os.remote.ui.screens.gesture.GestureControlViewModel
import com.antigravity.os.remote.ui.screens.onboarding.OnboardingScreen
import com.antigravity.os.remote.ui.screens.onboarding.OnboardingViewModel
import com.antigravity.os.remote.ui.screens.pairing.PairingScreen
import com.antigravity.os.remote.ui.screens.pairing.PairingViewModel
import com.antigravity.os.remote.ui.screens.remote.RemoteDashboardScreen
import com.antigravity.os.remote.ui.screens.remote.RemoteDashboardViewModel
import com.antigravity.os.remote.ui.screens.settings.SettingsScreen
import com.antigravity.os.remote.ui.screens.settings.SettingsViewModel
import com.antigravity.os.remote.ui.screens.splash.SplashScreen
import com.antigravity.os.remote.ui.screens.splash.SplashViewModel
import com.antigravity.os.remote.ui.screens.voice.VoiceAssistantScreen
import com.antigravity.os.remote.ui.screens.voice.VoiceAssistantViewModel

/**
 * Root navigation graph for the Anti-Gravity OS Remote application.
 *
 * Registers all screen composables with their respective ViewModels
 * and handles navigation state observation for automated transitions
 * (e.g., splash → onboarding → discovery).
 */
@Composable
fun AntiGravityNavGraph(
    navController: NavHostController,
    startDestination: String = NavRoutes.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) +
                slideInHorizontally(animationSpec = tween(300)) { it / 4 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(200)) +
                slideOutHorizontally(animationSpec = tween(200)) { -it / 4 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(200)) +
                slideInHorizontally(animationSpec = tween(200)) { -it / 4 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) +
                slideOutHorizontally(animationSpec = tween(300)) { it / 4 }
        }
    ) {
        splashScreen(navController)
        onboardingScreen(navController)
        discoveryScreen(navController)
        pairingScreen(navController)
        remoteDashboardScreen(navController)
        gestureControlScreen(navController)
        voiceAssistantScreen(navController)
        settingsScreen(navController)
        aiAutomationScreen(navController)
    }
}

// =============================================================================
// Screen Registration Extensions
// =============================================================================

/**
 * Splash screen — auto-navigates to Onboarding on completion.
 */
private fun NavGraphBuilder.splashScreen(navController: NavHostController) {
    composable(NavRoutes.Splash.route) {
        val viewModel: SplashViewModel = hiltViewModel()
        val navigate by viewModel.navigateToOnboarding.collectAsState()

        SplashScreen(
            onSplashComplete = {
                viewModel.onSplashComplete()
            }
        )

        if (navigate) {
            LaunchedEffect(Unit) {
                navController.navigate(NavRoutes.Onboarding.route) {
                    popUpTo(NavRoutes.Splash.route) { inclusive = true }
                }
            }
        }
    }
}

/**
 * Onboarding carousel — navigates to Discovery on "Get Started".
 */
private fun NavGraphBuilder.onboardingScreen(navController: NavHostController) {
    composable(NavRoutes.Onboarding.route) {
        val viewModel: OnboardingViewModel = hiltViewModel()
        val navigate by viewModel.navigateToDiscovery.collectAsState()

        OnboardingScreen(
            onGetStarted = { viewModel.onGetStarted() }
        )

        if (navigate) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed()
                navController.navigate(NavRoutes.Discovery.route) {
                    popUpTo(NavRoutes.Onboarding.route) { inclusive = true }
                }
            }
        }
    }
}

/**
 * Discovery screen — lists LAN-discovered and paired TVs.
 */
private fun NavGraphBuilder.discoveryScreen(navController: NavHostController) {
    composable(NavRoutes.Discovery.route) {
        val viewModel: DiscoveryViewModel = hiltViewModel()
        val devices by viewModel.devices.collectAsState()
        val isScanning by viewModel.isScanning.collectAsState()
        val navigateToPairing by viewModel.navigateToPairing.collectAsState()

        DiscoveryScreen(
            devices = devices,
            isScanning = isScanning,
            onScan = { viewModel.onScan() },
            onDeviceSelected = { device -> viewModel.onDeviceSelected(device) }
        )

        navigateToPairing?.let { device ->
            LaunchedEffect(device.id) {
                viewModel.onNavigationConsumed()
                navController.navigate(NavRoutes.Pairing.createRoute(device.id))
            }
        }
    }
}

/**
 * Pairing screen — 6-digit code entry for secure TV pairing.
 */
private fun NavGraphBuilder.pairingScreen(navController: NavHostController) {
    composable(
        route = NavRoutes.Pairing.route,
        arguments = listOf(
            navArgument(NavArgs.DEVICE_ID) { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val deviceId = backStackEntry.arguments?.getString(NavArgs.DEVICE_ID) ?: return@composable
        val viewModel: PairingViewModel = hiltViewModel()
        val pairingState by viewModel.pairingState.collectAsState()
        val navigateToRemote by viewModel.navigateToRemote.collectAsState()

        val device = pairingState.device

        if (device != null) {
            PairingScreen(
                tvDevice = device,
                pairingState = pairingState,
                onPairingCodeEntered = { code -> viewModel.onPairingCodeEntered(code) },
                onCancelPairing = { viewModel.onCancelPairing() },
                onRetryPairing = { viewModel.onRetryPairing() },
                onPairingSuccess = { viewModel.onPairingSuccess() }
            )
        }

        if (navigateToRemote) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed()
                navController.navigate(NavRoutes.RemoteDashboard.route) {
                    popUpTo(NavRoutes.Discovery.route) { inclusive = true }
                }
            }
        }
    }
}

/**
 * Main Remote Dashboard — primary TV control interface.
 */
private fun NavGraphBuilder.remoteDashboardScreen(navController: NavHostController) {
    composable(NavRoutes.RemoteDashboard.route) {
        val viewModel: RemoteDashboardViewModel = hiltViewModel()
        val connectedDevice by viewModel.connectedDevice.collectAsState()
        val connectionState by viewModel.connectionState.collectAsState()
        val suggestions by viewModel.suggestions.collectAsState()
        val volume by viewModel.volume.collectAsState()
        val isMuted by viewModel.isMuted.collectAsState()
        val currentApp by viewModel.currentApp.collectAsState()

        val navigateToGesture by viewModel.navigateToGesture.collectAsState()
        val navigateToVoice by viewModel.navigateToVoice.collectAsState()
        val navigateToSettings by viewModel.navigateToSettings.collectAsState()
        val navigateToApps by viewModel.navigateToApps.collectAsState()
        val navigateToDiscovery by viewModel.navigateToDiscovery.collectAsState()

        connectedDevice?.let { device ->
            RemoteDashboardScreen(
                connectedDevice = device,
                connectionState = connectionState,
                suggestions = suggestions,
                volume = volume,
                isMuted = isMuted,
                currentApp = currentApp,
                onDpadDirection = { viewModel.onDpadDirection(it) },
                onDpadCenter = { viewModel.onDpadCenter() },
                onMediaCommand = { viewModel.onMediaCommand(it) },
                onActionCommand = { viewModel.onActionCommand(it) },
                onVolumeChange = { viewModel.onVolumeChange(it) },
                onMuteToggle = { viewModel.onMuteToggle() },
                onLaunchApp = { viewModel.onLaunchApp(it) },
                onSuggestionTap = { viewModel.onSuggestionTap(it) },
                onDismissSuggestion = { viewModel.onDismissSuggestion(it) },
                onNavigateToGesture = { viewModel.onNavigateToGesture() },
                onNavigateToVoice = { viewModel.onNavigateToVoice() },
                onNavigateToSettings = { viewModel.onNavigateToSettings() },
                onNavigateToApps = { viewModel.onNavigateToApps() },
                onDisconnect = { viewModel.onDisconnect() },
                onReconnect = { viewModel.onReconnect() }
            )
        }

        // Navigation side-effects via LaunchedEffect
        if (navigateToGesture) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed("gesture")
                navController.navigate(NavRoutes.GestureControl.route)
            }
        }
        if (navigateToVoice) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed("voice")
                navController.navigate(NavRoutes.VoiceAssistant.route)
            }
        }
        if (navigateToSettings) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed("settings")
                navController.navigate(NavRoutes.Settings.route)
            }
        }
        if (navigateToApps) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed("apps")
                navController.navigate(NavRoutes.AiAutomation.route)
            }
        }
        if (navigateToDiscovery) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed("discovery")
                navController.navigate(NavRoutes.Discovery.route) {
                    popUpTo(NavRoutes.RemoteDashboard.route) { inclusive = true }
                }
            }
        }
    }
}

/**
 * Gesture Control screen — touchpad and air mouse.
 */
private fun NavGraphBuilder.gestureControlScreen(navController: NavHostController) {
    composable(NavRoutes.GestureControl.route) {
        val viewModel: GestureControlViewModel = hiltViewModel()

        GestureControlScreen(
            onTouchEvent = { viewModel.onTouchEvent(it) },
            onGestureAction = { viewModel.onGestureAction(it) },
            onDpadCommand = { viewModel.onDpadCommand(it) },
            onBack = { navController.popBackStack() }
        )
    }
}

/**
 * Voice Assistant screen — speech-to-text TV control.
 */
private fun NavGraphBuilder.voiceAssistantScreen(navController: NavHostController) {
    composable(NavRoutes.VoiceAssistant.route) {
        val viewModel: VoiceAssistantViewModel = hiltViewModel()
        val isListening by viewModel.isListening.collectAsState()
        val transcribedText by viewModel.transcribedText.collectAsState()
        val voiceHistory by viewModel.voiceHistory.collectAsState()
        val recentCommands by viewModel.recentCommands.collectAsState()

        VoiceAssistantScreen(
            isListening = isListening,
            transcribedText = transcribedText,
            voiceHistory = voiceHistory,
            recentCommands = recentCommands,
            onStartListening = { viewModel.onStartListening() },
            onStopListening = { viewModel.onStopListening() },
            onSendCommand = { viewModel.onSendCommand(it) },
            onQuickAction = { action, label -> viewModel.onQuickAction(action, label) },
            onBack = { navController.popBackStack() }
        )
    }
}

/**
 * Settings & Device Management screen.
 */
private fun NavGraphBuilder.settingsScreen(navController: NavHostController) {
    composable(NavRoutes.Settings.route) {
        val viewModel: SettingsViewModel = hiltViewModel()
        val pairedDevices by viewModel.pairedDevices.collectAsState()
        val activeRoutines by viewModel.activeRoutines.collectAsState()
        val appVersion by viewModel.appVersion.collectAsState()
        val hapticEnabled by viewModel.hapticEnabled.collectAsState()
        val biometricEnabled by viewModel.biometricEnabled.collectAsState()
        val autoConnect by viewModel.autoConnect.collectAsState()
        val keepAliveService by viewModel.keepAliveService.collectAsState()
        val voiceWakeEnabled by viewModel.voiceWakeEnabled.collectAsState()
        val aiSuggestionsEnabled by viewModel.aiSuggestionsEnabled.collectAsState()
        val navigateToRoutines by viewModel.navigateToRoutines.collectAsState()

        SettingsScreen(
            pairedDevices = pairedDevices,
            activeRoutines = activeRoutines,
            appVersion = appVersion,
            hapticEnabled = hapticEnabled,
            biometricEnabled = biometricEnabled,
            autoConnect = autoConnect,
            keepAliveService = keepAliveService,
            voiceWakeEnabled = voiceWakeEnabled,
            aiSuggestionsEnabled = aiSuggestionsEnabled,
            onHapticToggle = { viewModel.onHapticToggle(it) },
            onBiometricToggle = { viewModel.onBiometricToggle(it) },
            onAutoConnectToggle = { viewModel.onAutoConnectToggle(it) },
            onKeepAliveToggle = { viewModel.onKeepAliveToggle(it) },
            onVoiceWakeToggle = { viewModel.onVoiceWakeToggle(it) },
            onAiSuggestionsToggle = { viewModel.onAiSuggestionsToggle(it) },
            onDeviceSelected = { viewModel.onDeviceSelected(it) },
            onUnpairDevice = { viewModel.onUnpairDevice(it) },
            onRenameDevice = { device, name -> viewModel.onRenameDevice(device, name) },
            onToggleFavorite = { viewModel.onToggleFavorite(it) },
            onClearVoiceHistory = { viewModel.onClearVoiceHistory() },
            onClearBehaviorData = { viewModel.onClearBehaviorData() },
            onNavigateToRoutines = { viewModel.onNavigateToRoutines() },
            onBack = { navController.popBackStack() }
        )

        if (navigateToRoutines) {
            LaunchedEffect(Unit) {
                viewModel.onNavigationConsumed()
                navController.navigate(NavRoutes.AiAutomation.route)
            }
        }
    }
}

/**
 * AI Automation & Insights screen.
 */
private fun NavGraphBuilder.aiAutomationScreen(navController: NavHostController) {
    composable(NavRoutes.AiAutomation.route) {
        val viewModel: AiAutomationViewModel = hiltViewModel()
        val suggestions by viewModel.suggestions.collectAsState()
        val activeRoutines by viewModel.activeRoutines.collectAsState()
        val topActions by viewModel.topActions.collectAsState()
        val peakHours by viewModel.peakHours.collectAsState()
        val connectedDeviceName by viewModel.connectedDeviceName.collectAsState()

        AiAutomationScreen(
            suggestions = suggestions,
            activeRoutines = activeRoutines,
            topActions = topActions,
            peakHours = peakHours,
            connectedDeviceName = connectedDeviceName,
            onSuggestionTap = { viewModel.onSuggestionTap(it) },
            onDismissSuggestion = { viewModel.onDismissSuggestion(it) },
            onToggleRoutine = { routine, enabled -> viewModel.onToggleRoutine(routine, enabled) },
            onDeleteRoutine = { viewModel.onDeleteRoutine(it) },
            onEditRoutine = { viewModel.onEditRoutine(it) },
            onCreateRoutine = { viewModel.onCreateRoutine() },
            onBack = { navController.popBackStack() }
        )
    }
}