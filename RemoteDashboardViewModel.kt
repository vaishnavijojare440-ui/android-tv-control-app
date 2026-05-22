package com.antigravity.os.remote.ui.screens.remote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.network.websocket.WebSocketManager
import com.antigravity.os.remote.data.repository.AiRepository
import com.antigravity.os.remote.data.repository.DeviceRepository
import com.antigravity.os.remote.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the main Remote Control Dashboard.
 *
 * Manages the real-time connection to a TV device, processes
 * user input from the remote UI, and coordinates WebSocket
 * command dispatch. Also tracks volume, mute state, and
 * AI-powered contextual suggestions.
 */
@HiltViewModel
class RemoteDashboardViewModel @Inject constructor(
    private val webSocketManager: WebSocketManager,
    private val deviceRepository: DeviceRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    // === Connection State ===
    private val _connectionState = MutableStateFlow(ConnectionState())
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    // === Connected Device ===
    private val _connectedDevice = MutableStateFlow<TvDevice?>(null)
    val connectedDevice: StateFlow<TvDevice?> = _connectedDevice.asStateFlow()

    // === Volume & Mute ===
    private val _volume = MutableStateFlow(50)
    val volume: StateFlow<Int> = _volume.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    // === Current App ===
    private val _currentApp = MutableStateFlow<String?>(null)
    val currentApp: StateFlow<String?> = _currentApp.asStateFlow()

    // === AI Suggestions ===
    private val _suggestions = MutableStateFlow<List<SmartSuggestion>>(emptyList())
    val suggestions: StateFlow<List<SmartSuggestion>> = _suggestions.asStateFlow()

    // === Navigation Events ===
    private val _navigateToGesture = MutableStateFlow(false)
    val navigateToGesture: StateFlow<Boolean> = _navigateToGesture.asStateFlow()

    private val _navigateToVoice = MutableStateFlow(false)
    val navigateToVoice: StateFlow<Boolean> = _navigateToVoice.asStateFlow()

    private val _navigateToSettings = MutableStateFlow(false)
    val navigateToSettings: StateFlow<Boolean> = _navigateToSettings.asStateFlow()

    private val _navigateToApps = MutableStateFlow(false)
    val navigateToApps: StateFlow<Boolean> = _navigateToApps.asStateFlow()

    private val _navigateToDiscovery = MutableStateFlow(false)
    val navigateToDiscovery: StateFlow<Boolean> = _navigateToDiscovery.asStateFlow()

    init {
        observeConnection()
        loadAiSuggestions()
        startSuggestionRefresh()
    }

    /**
     * Observe WebSocket connection state and update UI state.
     */
    private fun observeConnection() {
        viewModelScope.launch {
            webSocketManager.connectionState.collect { state ->
                _connectionState.value = state
            }
        }
    }

    /**
     * Connect to a specific TV device via WebSocket.
     */
    fun connectToDevice(device: TvDevice) {
        _connectedDevice.value = device
        viewModelScope.launch {
            webSocketManager.connect(device, useSecure = true)
            deviceRepository.updateLastConnected(device.id)
        }
    }

    // === D-Pad Commands ===

    fun onDpadDirection(direction: RemoteCommand) {
        webSocketManager.sendCommand(direction)
    }

    fun onDpadCenter() {
        webSocketManager.sendCommand(RemoteCommand.DPAD_CENTER)
    }

    // === Media Commands ===

    fun onMediaCommand(command: RemoteCommand) {
        webSocketManager.sendCommand(command)
    }

    // === Quick Action Commands ===

    fun onActionCommand(command: RemoteCommand) {
        webSocketManager.sendCommand(command)
    }

    // === Volume Control ===

    fun onVolumeChange(newVolume: Int) {
        _volume.value = newVolume.coerceIn(0, 100)
        webSocketManager.sendVolumeCommand("set", _volume.value)

        if (_isMuted.value && newVolume > 0) {
            _isMuted.value = false
        }
    }

    fun onMuteToggle() {
        _isMuted.value = !_isMuted.value
        if (_isMuted.value) {
            webSocketManager.sendVolumeCommand("mute")
        } else {
            webSocketManager.sendVolumeCommand("unmute")
        }
    }

    // === App Launching ===

    fun onLaunchApp(appCommand: AppLaunchCommand) {
        webSocketManager.launchApp(appCommand)
    }

    // === AI Suggestions ===

    private fun loadAiSuggestions() {
        viewModelScope.launch {
            // Generate contextual suggestions based on time of day, usage patterns
            // For now, provide default suggestions
            _suggestions.value = generateDefaultSuggestions()
        }
    }

    private fun startSuggestionRefresh() {
        viewModelScope.launch {
            while (true) {
                delay(30_000) // Refresh every 30 seconds
                _suggestions.value = generateDefaultSuggestions()
            }
        }
    }

    fun onSuggestionTap(suggestion: SmartSuggestion) {
        // Execute the suggested action
        webSocketManager.sendCommand(RemoteCommand.ASSISTANT)
    }

    fun onDismissSuggestion(suggestion: SmartSuggestion) {
        _suggestions.value = _suggestions.value.filter { it.id != suggestion.id }
    }

    private fun generateDefaultSuggestions(): List<SmartSuggestion> {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val suggestions = mutableListOf<SmartSuggestion>()

        when {
            hour in 6..10 -> {
                suggestions.add(
                    SmartSuggestion(
                        id = "morning_news",
                        title = "Morning News",
                        description = "Start your day with news headlines",
                        category = SuggestionCategory.APP_LAUNCH,
                        confidence = 0.82f,
                        action = "LAUNCH_NEWS"
                    )
                )
            }
            hour in 18..23 -> {
                suggestions.add(
                    SmartSuggestion(
                        id = "evening_movie",
                        title = "Movie Night",
                        description = "Resume your watchlist",
                        category = SuggestionCategory.APP_LAUNCH,
                        confidence = 0.75f,
                        action = "OPEN_MOVIES"
                    )
                )
            }
        }

        suggestions.add(
            SmartSuggestion(
                id = "volume_optimize",
                title = "Optimize Volume",
                description = "Auto-adjust for current ambient noise",
                category = SuggestionCategory.VOLUME_ADJUST,
                confidence = 0.68f,
                action = "AUTO_VOLUME"
            )
        )

        return suggestions
    }

    // === Disconnect ===

    fun onDisconnect() {
        webSocketManager.disconnect()
        _connectedDevice.value = null
        _navigateToDiscovery.value = true
    }

    fun onReconnect() {
        val device = _connectedDevice.value ?: return
        connectToDevice(device)
    }

    // === Navigation ===

    fun onNavigateToGesture() { _navigateToGesture.value = true }
    fun onNavigateToVoice() { _navigateToVoice.value = true }
    fun onNavigateToSettings() { _navigateToSettings.value = true }
    fun onNavigateToApps() { _navigateToApps.value = true }

    fun onNavigationConsumed(target: String) {
        when (target) {
            "gesture" -> _navigateToGesture.value = false
            "voice" -> _navigateToVoice.value = false
            "settings" -> _navigateToSettings.value = false
            "apps" -> _navigateToApps.value = false
            "discovery" -> _navigateToDiscovery.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Do NOT disconnect here — connection persists across navigation
    }
}