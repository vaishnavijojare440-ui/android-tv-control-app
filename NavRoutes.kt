package com.antigravity.os.remote.ui.navigation

import com.antigravity.os.remote.domain.model.TvDevice

/**
 * Navigation route definitions for the Anti-Gravity OS Remote app.
 *
 * Using a sealed class hierarchy for type-safe route arguments
 * alongside string-based routes for Navigation Compose.
 */
sealed class NavRoutes(val route: String) {

    /** Animated cinematic splash screen. */
    data object Splash : NavRoutes("splash")

    /** Onboarding carousel (first-launch only). */
    data object Onboarding : NavRoutes("onboarding")

    /** TV device discovery via mDNS / NSD scanning. */
    data object Discovery : NavRoutes("discovery")

    /** Pairing screen — requires a TV device argument. */
    data object Pairing : NavRoutes("pairing/{deviceId}") {
        fun createRoute(deviceId: String): String = "pairing/$deviceId"
    }

    /** Main remote control dashboard. */
    data object RemoteDashboard : NavRoutes("remote_dashboard")

    /** Gesture control touchpad and air mouse screen. */
    data object GestureControl : NavRoutes("gesture_control")

    /** Voice assistant with speech recognition. */
    data object VoiceAssistant : NavRoutes("voice_assistant")

    /** Settings and device management screen. */
    data object Settings : NavRoutes("settings")

    /** AI automation, routines, and behavior insights. */
    data object AiAutomation : NavRoutes("ai_automation")

    companion object {
        /** All top-level destinations for the bottom nav or back stack root. */
        val allDestinations = listOf(
            Splash,
            Onboarding,
            Discovery,
            RemoteDashboard,
            Settings,
            AiAutomation
        )
    }
}

/**
 * Navigation argument keys used across the graph.
 */
object NavArgs {
    const val DEVICE_ID = "deviceId"
    const val DEVICE = "device"
}