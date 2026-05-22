package com.antigravity.os.remote.domain.model

import java.util.UUID

/**
 * Represents a discovered or paired Android TV device.
 * Contains all metadata needed for connection and display.
 */
data class TvDevice(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val customName: String? = null,
    val ipAddress: String,
    val port: Int = 6466,
    val macAddress: String? = null,
    val deviceType: DeviceType = DeviceType.ANDROID_TV,
    val manufacturer: String = "Unknown",
    val model: String = "Unknown",
    val osVersion: String = "Unknown",
    val castVersion: String? = null,
    val isPaired: Boolean = false,
    val pairingCode: String? = null,
    val lastConnected: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val signalStrength: Int = 0, // 0-100
    val servicePorts: ServicePorts = ServicePorts(),
    val capabilities: DeviceCapabilities = DeviceCapabilities()
)

/**
 * Supported device types for discovery
 */
enum class DeviceType(val displayName: String, val serviceType: String) {
    ANDROID_TV("Android TV", "_androidtvremote._tcp"),
    CHROMECAST("Chromecast", "_googlecast._tcp"),
    GOOGLE_TV("Google TV", "_androidtvremote._tcp"),
    NVIDIA_SHIELD("NVIDIA Shield", "_androidtvremote._tcp"),
    AMAZON_FIRE_TV("Fire TV", "_amzn-alexa._tcp"),
    ROKU("Roku", "_roku-rcp._tcp"),
    LG_WEBOS("LG webOS", "_lg-webos._tcp"),
    SAMSUNG_TIZEN("Samsung Tizen", "_samsung-tv._tcp"),
    UNKNOWN("Unknown Device", "_unknown._tcp");

    companion object {
        fun fromServiceType(serviceType: String): DeviceType {
            return entries.find { it.serviceType == serviceType } ?: UNKNOWN
        }
    }
}

/**
 * Service ports for various TV protocols
 */
data class ServicePorts(
    val remoteControl: Int = 6466,      // Android TV Remote
    val webSocket: Int = 6466,          // WebSocket for remote
    val googleCast: Int = 8008,         // Google Cast
    val dlna: Int = 2869,               // DLNA
    val http: Int = 80,                 // HTTP
    val https: Int = 443,               // HTTPS
    val adb: Int = 5555                 // ADB debugging
)

/**
 * Device capabilities detected during discovery
 */
data class DeviceCapabilities(
    val supportsVoiceSearch: Boolean = true,
    val supportsKeyboard: Boolean = true,
    val supportsGameController: Boolean = false,
    val supportsBluetooth: Boolean = true,
    val supports4k: Boolean = true,
    val supportsHDR: Boolean = true,
    val supportsDolbyAtmos: Boolean = false,
    val supportsScreenMirroring: Boolean = true,
    val supportsAppLaunch: Boolean = true,
    val supportsVolumeControl: Boolean = true,
    val supportsPowerControl: Boolean = true,
    val supportsTextInput: Boolean = true,
    val supportsMouseMode: Boolean = true,
    val maxTouches: Int = 5
)

/**
 * Remote control command types sent to the TV
 */
enum class RemoteCommand(val code: String, val keyCode: Int) {
    POWER("POWER", 26),
    SLEEP("SLEEP", 223),
    WAKE("WAKE", 224),
    VOLUME_UP("VOLUME_UP", 24),
    VOLUME_DOWN("VOLUME_DOWN", 25),
    MUTE("MUTE", 164),
    UNMUTE("UNMUTE", 164),
    DPAD_UP("DPAD_UP", 19),
    DPAD_DOWN("DPAD_DOWN", 20),
    DPAD_LEFT("DPAD_LEFT", 21),
    DPAD_RIGHT("DPAD_RIGHT", 22),
    DPAD_CENTER("DPAD_CENTER", 23),
    HOME("HOME", 3),
    BACK("BACK", 4),
    MENU("MENU", 82),
    SEARCH("SEARCH", 84),
    ASSISTANT("ASSISTANT", 219),
    MEDIA_PLAY("MEDIA_PLAY", 126),
    MEDIA_PAUSE("MEDIA_PAUSE", 127),
    MEDIA_PLAY_PAUSE("MEDIA_PLAY_PAUSE", 85),
    MEDIA_STOP("MEDIA_STOP", 86),
    MEDIA_NEXT("MEDIA_NEXT", 87),
    MEDIA_PREVIOUS("MEDIA_PREVIOUS", 88),
    MEDIA_FAST_FORWARD("MEDIA_FAST_FORWARD", 90),
    MEDIA_REWIND("MEDIA_REWIND", 89),
    CHANNEL_UP("CHANNEL_UP", 166),
    CHANNEL_DOWN("CHANNEL_DOWN", 167),
    NETFLIX("NETFLIX", 0),
    YOUTUBE("YOUTUBE", 0),
    PRIME_VIDEO("PRIME_VIDEO", 0),
    DISNEY_PLUS("DISNEY_PLUS", 0),
    HBO_MAX("HBO_MAX", 0),
    SETTINGS("SETTINGS", 176),
    INPUT_SOURCE("INPUT_SOURCE", 178),
    INFO("INFO", 165),
    KEYBOARD("KEYBOARD", 0),
    TOUCHPAD_MODE("TOUCHPAD_MODE", 0),
    AIR_MOUSE_MODE("AIR_MOUSE_MODE", 0),
    CUSTOM("CUSTOM", 0)
}

/**
 * Touchpad input data for gesture control
 */
data class TouchpadInput(
    val x: Float,
    val y: Float,
    val action: TouchAction,
    val timestamp: Long = System.currentTimeMillis(),
    val pressure: Float = 1.0f,
    val fingerCount: Int = 1
)

enum class TouchAction {
    DOWN, MOVE, UP, TAP, DOUBLE_TAP, LONG_PRESS, SWIPE_LEFT,
    SWIPE_RIGHT, SWIPE_UP, SWIPE_DOWN, PINCH_IN, PINCH_OUT
}

/**
 * Text input command for TV keyboard
 */
data class TextInputCommand(
    val text: String,
    val label: String? = null,
    val inputType: TextInputType = TextInputType.NORMAL
)

enum class TextInputType {
    NORMAL, URL, EMAIL, NUMBER, PASSWORD, SEARCH
}

/**
 * App launch command for TV apps
 */
data class AppLaunchCommand(
    val packageName: String,
    val appName: String,
    val deepLink: String? = null,
    val appCategory: AppCategory = AppCategory.OTHER
)

enum class AppCategory(val displayName: String) {
    STREAMING("Streaming"),
    GAMES("Games"),
    MUSIC("Music"),
    SOCIAL("Social"),
    UTILITIES("Utilities"),
    SETTINGS("Settings"),
    OTHER("Other")
}

/**
 * Voice command data
 */
data class VoiceCommand(
    val query: String,
    val locale: String = "en-US",
    val confidence: Float = 0.0f,
    val isFinal: Boolean = true,
    val action: VoiceAction = VoiceAction.SEARCH
)

enum class VoiceAction {
    SEARCH, COMMAND, QUESTION, APP_LAUNCH, MEDIA_CONTROL, SYSTEM
}