package com.antigravity.os.remote.ui.screens.gesture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.network.websocket.WebSocketManager
import com.antigravity.os.remote.domain.model.RemoteCommand
import com.antigravity.os.remote.domain.model.TouchAction
import com.antigravity.os.remote.domain.model.TouchpadInput
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * ViewModel for the Gesture Control screen.
 *
 * Processes touchpad input events from the Compose UI and
 * forwards them as structured [TouchpadInput] or D-Pad
 * commands to the WebSocket manager for TV control.
 */
@HiltViewModel
class GestureControlViewModel @Inject constructor(
    private val webSocketManager: WebSocketManager
) : ViewModel() {

    private val _lastGesture = MutableStateFlow("")
    val lastGesture: StateFlow<String> = _lastGesture.asStateFlow()

    init {
        // No initial setup needed
    }

    /**
     * Forward raw touchpad input events (move, scroll, pinch)
     * to the WebSocket layer for transmission to the TV.
     */
    fun onTouchEvent(input: TouchpadInput) {
        webSocketManager.sendTouchpadInput(input)
    }

    /**
     * Handle discrete gesture actions (tap, double-tap, long-press).
     */
    fun onGestureAction(action: TouchAction) {
        when (action) {
            TouchAction.TAP -> {
                webSocketManager.sendCommand(RemoteCommand.DPAD_CENTER)
                _lastGesture.value = "Tap"
            }
            TouchAction.DOUBLE_TAP -> {
                webSocketManager.sendCommand(RemoteCommand.DPAD_CENTER)
                _lastGesture.value = "Double Tap"
            }
            TouchAction.LONG_PRESS -> {
                webSocketManager.sendCommand(RemoteCommand.MENU)
                _lastGesture.value = "Long Press"
            }
            TouchAction.SWIPE_UP -> {
                webSocketManager.sendDpadCommand("up")
                _lastGesture.value = "Swipe Up"
            }
            TouchAction.SWIPE_DOWN -> {
                webSocketManager.sendDpadCommand("down")
                _lastGesture.value = "Swipe Down"
            }
        }
    }

    /**
     * Send traditional D-Pad commands (fallback for non-touch users).
     */
    fun onDpadCommand(direction: String) {
        webSocketManager.sendDpadCommand(direction)
        _lastGesture.value = "D-Pad: ${direction.replaceFirstChar { it.uppercase() }}"
    }

    override fun onCleared() {
        super.onCleared()
    }
}