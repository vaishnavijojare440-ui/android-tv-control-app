package com.antigravity.os.remote.ui.screens.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.network.websocket.WebSocketManager
import com.antigravity.os.remote.data.repository.AiRepository
import com.antigravity.os.remote.domain.model.VoiceAction
import com.antigravity.os.remote.domain.model.VoiceCommand
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Voice Assistant screen.
 *
 * Manages speech recognition state, processes transcribed
 * commands, maintains voice command history, and dispatches
 * recognized commands to the TV via WebSocket.
 */
@HiltViewModel
class VoiceAssistantViewModel @Inject constructor(
    private val webSocketManager: WebSocketManager,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _transcribedText = MutableStateFlow("")
    val transcribedText: StateFlow<String> = _transcribedText.asStateFlow()

    private val _voiceHistory = MutableStateFlow<List<VoiceCommand>>(emptyList())
    val voiceHistory: StateFlow<List<VoiceCommand>> = _voiceHistory.asStateFlow()

    private val _recentCommands = MutableStateFlow<List<String>>(emptyList())
    val recentCommands: StateFlow<List<String>> = _recentCommands.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _autoStopTimer = MutableStateFlow(false)
    val autoStopTimer: StateFlow<Boolean> = _autoStopTimer.asStateFlow()

    init {
        loadVoiceHistory()
    }

    /**
     * Begin listening for voice input.
     * Sets up a timeout to auto-stop after MAX_LISTEN_DURATION.
     */
    fun onStartListening() {
        _isListening.value = true
        _transcribedText.value = ""
        _errorMessage.value = null

        viewModelScope.launch {
            delay(MAX_LISTEN_DURATION_MS)
            if (_isListening.value) {
                stopListening()
            }
        }
    }

    /**
     * Stop listening and finalize transcribed text.
     */
    fun onStopListening() {
        stopListening()
    }

    private fun stopListening() {
        _isListening.value = false

        // If text was captured, auto-send as voice command
        val text = _transcribedText.value.trim()
        if (text.isNotEmpty()) {
            val voiceCommand = VoiceCommand(
                query = text,
                confidence = 0.85f,
                action = inferAction(text)
            )
            onSendCommand(voiceCommand)
        }
    }

    /**
     * Send a parsed voice command to the TV via WebSocket
     * and persist it to voice history.
     */
    fun onSendCommand(command: VoiceCommand) {
        // Log the command in local history
        viewModelScope.launch {
            aiRepository.saveVoiceEntry(command, null)
            loadVoiceHistory()
            _recentCommands.value = (_recentCommands.value + command.query)
                .takeLast(MAX_RECENT)

            // Send to TV
            webSocketManager.sendVoiceCommand(command)

            // Track behavior for AI learning
            aiRepository.trackAction(
                com.antigravity.os.remote.domain.model.UserBehaviorData(
                    actionType = "VOICE_COMMAND",
                    deviceId = null,
                    context = command.query,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    /**
     * Execute a quick voice action with predefined text.
     */
    fun onQuickAction(action: VoiceAction, label: String) {
        val voiceCommand = VoiceCommand(
            query = label,
            confidence = 1.0f,
            action = action
        )
        _transcribedText.value = label
        onSendCommand(voiceCommand)
    }

    /**
     * Update transcribed text in real-time as speech recognition
     * produces partial results.
     */
    fun updateTranscribedText(text: String) {
        _transcribedText.value = text
    }

    private fun loadVoiceHistory() {
        viewModelScope.launch {
            aiRepository.getVoiceHistory()
                .catch { emit(emptyList()) }
                .collect { history ->
                    _voiceHistory.value = history
                    _recentCommands.value = history
                        .map { it.query }
                        .distinct()
                        .take(MAX_RECENT)
                }
        }
    }

    /**
     * Infer the most likely [VoiceAction] from transcribed text.
     * Simple keyword matching; in production this would use NLP/ML.
     */
    private fun inferAction(text: String): VoiceAction {
        val lower = text.lowercase()
        return when {
            lower.contains("open") || lower.contains("launch") || lower.contains("start") ->
                VoiceAction.APP_LAUNCH
            lower.contains("play") || lower.contains("pause") || lower.contains("resume") ->
                VoiceAction.MEDIA_CONTROL
            lower.contains("volume") || lower.contains("mute") || lower.contains("louder") || lower.contains("quieter") ->
                VoiceAction.MEDIA_CONTROL
            lower.contains("search") || lower.contains("find") || lower.contains("look") ->
                VoiceAction.SEARCH
            lower.contains("navigate") || lower.contains("go to") || lower.contains("move") ->
                VoiceAction.COMMAND
            lower.contains("turn off") || lower.contains("power") || lower.contains("shutdown") ->
                VoiceAction.SYSTEM
            else -> VoiceAction.SEARCH
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    companion object {
        private const val MAX_LISTEN_DURATION_MS = 10_000L
        private const val MAX_RECENT = 8
    }
}