package com.antigravity.os.remote.domain.model

/**
 * Represents the current connection state to a TV device.
 */
data class ConnectionState(
    val deviceId: String? = null,
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val lastError: String? = null,
    val latencyMs: Long = 0,
    val signalStrength: Int = 0,
    val connectedSince: Long? = null,
    val reconnectAttempts: Int = 0,
    val isSecure: Boolean = false,
    val protocol: ConnectionProtocol = ConnectionProtocol.WEBSOCKET,
    val batteryLevel: Int? = null
)

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    PAIRING,
    PAIRED,
    RECONNECTING,
    ERROR,
    TIMEOUT
}

enum class ConnectionProtocol {
    WEBSOCKET,
    GOOGLE_CAST,
    BLUETOOTH,
    TCP,
    HTTP,
    ADB
}

/**
 * AI-powered smart automation routine
 */
data class SmartRoutine(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val icon: String = "🤖",
    val triggers: List<RoutineTrigger> = emptyList(),
    val actions: List<RoutineAction> = emptyList(),
    val isEnabled: Boolean = true,
    val lastExecuted: Long? = null,
    val timesExecuted: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class RoutineTrigger(
    val type: TriggerType,
    val value: String,
    val timeRange: String? = null,
    val daysOfWeek: List<Int>? = null
)

enum class TriggerType {
    TIME,
    DEVICE_CONNECTED,
    DEVICE_DISCONNECTED,
    APP_LAUNCHED,
    VOICE_COMMAND,
    LOCATION,
    BATTERY_LOW,
    WIFI_NETWORK
}

data class RoutineAction(
    val command: String,
    val deviceId: String? = null,
    val delayMs: Long = 0,
    val params: Map<String, String> = emptyMap()
)

/**
 * AI learning data for user behavior
 */
data class UserBehaviorData(
    val id: String = java.util.UUID.randomUUID().toString(),
    val actionType: String,
    val deviceId: String?,
    val timestamp: Long = System.currentTimeMillis(),
    val dayOfWeek: Int = 0,
    val hourOfDay: Int = 0,
    val duration: Long = 0,
    val context: String? = null,
    val frequency: Int = 1
)

/**
 * AI suggestion for the user
 */
data class SmartSuggestion(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val icon: String = "💡",
    val action: String,
    val confidence: Float = 0.0f,
    val category: SuggestionCategory = SuggestionCategory.GENERAL,
    val dismissable: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

enum class SuggestionCategory {
    APP_LAUNCH,
    VOLUME_ADJUST,
    ROUTINE_SUGGESTION,
    DEVICE_SWITCH,
    GENERAL,
    QUICK_ACTION
}