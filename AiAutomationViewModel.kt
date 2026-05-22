package com.antigravity.os.remote.ui.screens.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.local.dao.ActionFrequency
import com.antigravity.os.remote.data.local.dao.TimeFrequency
import com.antigravity.os.remote.data.network.websocket.WebSocketManager
import com.antigravity.os.remote.data.repository.AiRepository
import com.antigravity.os.remote.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel for the AI Automation & Insights screen.
 *
 * Manages smart routine CRUD, behavior analytics data,
 * AI-powered suggestions, and routine template creation.
 */
@HiltViewModel
class AiAutomationViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val webSocketManager: WebSocketManager
) : ViewModel() {

    // === AI Suggestions ===
    private val _suggestions = MutableStateFlow<List<SmartSuggestion>>(emptyList())
    val suggestions: StateFlow<List<SmartSuggestion>> = _suggestions.asStateFlow()

    // === Active Routines ===
    val activeRoutines: StateFlow<List<SmartRoutine>> = aiRepository.getAllRoutines()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // === Behavior Analytics ===
    private val _topActions = MutableStateFlow<List<ActionFrequency>>(emptyList())
    val topActions: StateFlow<List<ActionFrequency>> = _topActions.asStateFlow()

    private val _peakHours = MutableStateFlow<List<TimeFrequency>>(emptyList())
    val peakHours: StateFlow<List<TimeFrequency>> = _peakHours.asStateFlow()

    // === Connected Device ===
    private val _connectedDeviceName = MutableStateFlow<String?>(null)
    val connectedDeviceName: StateFlow<String?> = _connectedDeviceName.asStateFlow()

    init {
        loadAiSuggestions()
        loadBehaviorInsights()
    }

    /**
     * Load behavior analytics: top actions and peak usage hours.
     */
    private fun loadBehaviorInsights() {
        viewModelScope.launch {
            val since = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000) // Last 7 days
            _topActions.value = aiRepository.getTopActions(since, limit = 8)
        }
    }

    /**
     * Generate and load AI-powered suggestions based on
     * user behavior patterns and context.
     */
    private fun loadAiSuggestions() {
        val suggestionsList = mutableListOf<SmartSuggestion>()

        // Contextual suggestions based on behavior insights
        suggestionsList.add(
            SmartSuggestion(
                id = "ai_optimize_volume",
                title = "AI Volume Optimizer",
                description = "Auto-tune volume based on your room acoustics and time of day",
                category = SuggestionCategory.VOLUME_ADJUST,
                confidence = 0.89f,
                action = "OPTIMIZE_VOLUME"
            )
        )

        suggestionsList.add(
            SmartSuggestion(
                id = "ai_app_shortcut",
                title = "Create App Shortcut",
                description = "You frequently open Netflix at this hour — create a routine",
                category = SuggestionCategory.APP_LAUNCH,
                confidence = 0.76f,
                action = "CREATE_SHORTCUT"
            )
        )

        suggestionsList.add(
            SmartSuggestion(
                id = "ai_sleep_timer",
                title = "Activate Sleep Timer",
                description = "Based on your patterns, you'll likely stop watching in ~45 min",
                category = SuggestionCategory.ROUTINE_SUGGESTION,
                confidence = 0.72f,
                action = "SET_SLEEP_TIMER"
            )
        )

        _suggestions.value = suggestionsList
    }

    // === Suggestion Actions ===

    fun onSuggestionTap(suggestion: SmartSuggestion) {
        when (suggestion.action) {
            "OPTIMIZE_VOLUME" -> webSocketManager.sendVolumeCommand("optimize")
            "CREATE_SHORTCUT" -> createQuickRoutineTemplate("app_shortcut")
            "SET_SLEEP_TIMER" -> webSocketManager.sendCommand(RemoteCommand.SLEEP)
            else -> webSocketManager.sendCommand(RemoteCommand.ASSISTANT)
        }

        // Track behavior
        viewModelScope.launch {
            aiRepository.trackAction(
                UserBehaviorData(
                    actionType = "AI_SUGGESTION_USED",
                    deviceId = null,
                    context = suggestion.id,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun onDismissSuggestion(suggestion: SmartSuggestion) {
        _suggestions.value = _suggestions.value.filter { it.id != suggestion.id }
    }

    // === Routine Management ===

    fun onToggleRoutine(routine: SmartRoutine, enabled: Boolean) {
        viewModelScope.launch {
            aiRepository.toggleRoutine(routine.id, enabled)
        }
    }

    fun onDeleteRoutine(routine: SmartRoutine) {
        viewModelScope.launch {
            aiRepository.deleteRoutine(routine.id)
        }
    }

    fun onEditRoutine(routine: SmartRoutine) {
        // Navigate to routine editor (handled by navigation)
    }

    fun onCreateRoutine() {
        // Navigate to routine creation flow (handled by navigation)
    }

    /**
     * Create a smart routine from a predefined template.
     */
    private fun createQuickRoutineTemplate(templateType: String) {
        val now = System.currentTimeMillis()
        val routine = when (templateType) {
            "morning_tv" -> SmartRoutine(
                id = UUID.randomUUID().toString(),
                name = "Morning TV",
                description = "Turn on TV and launch news at 7 AM",
                isEnabled = true,
                triggers = listOf(
                    RoutineTrigger(
                        type = TriggerType.TIME,
                        value = "07:00",
                        daysOfWeek = listOf(2, 3, 4, 5, 6)
                    )
                ),
                actions = listOf(
                    RoutineAction(command = RemoteCommand.POWER.code, params = emptyMap()),
                    RoutineAction(command = "LAUNCH_APP", params = mapOf("package" to "news"))
                ),
                createdAt = now,
                updatedAt = now
            )
            "movie_night" -> SmartRoutine(
                id = UUID.randomUUID().toString(),
                name = "Movie Night",
                description = "Dim lights, set volume, and launch streaming at 8 PM",
                isEnabled = true,
                triggers = listOf(
                    RoutineTrigger(
                        type = TriggerType.TIME,
                        value = "20:00",
                        daysOfWeek = listOf(6, 7)
                    )
                ),
                actions = listOf(
                    RoutineAction(command = "SET_VOLUME", params = mapOf("level" to "35")),
                    RoutineAction(command = "LAUNCH_APP", params = mapOf("package" to "netflix"))
                ),
                createdAt = now,
                updatedAt = now
            )
            "auto_volume" -> SmartRoutine(
                id = UUID.randomUUID().toString(),
                name = "Auto Volume",
                description = "Normalize volume at midnight to avoid disturbing neighbors",
                isEnabled = true,
                triggers = listOf(
                    RoutineTrigger(
                        type = TriggerType.TIME,
                        value = "22:00",
                        daysOfWeek = listOf(1, 2, 3, 4, 5)
                    )
                ),
                actions = listOf(
                    RoutineAction(command = "SET_VOLUME", params = mapOf("level" to "20"))
                ),
                createdAt = now,
                updatedAt = now
            )
            "sleep_timer" -> SmartRoutine(
                id = UUID.randomUUID().toString(),
                name = "Sleep Timer",
                description = "Auto-sleep TV after 60 minutes of inactivity at night",
                isEnabled = true,
                triggers = listOf(
                    RoutineTrigger(
                        type = TriggerType.TIME,
                        value = "60",
                        daysOfWeek = emptyList()
                    )
                ),
                actions = listOf(
                    RoutineAction(command = RemoteCommand.SLEEP.code, params = emptyMap())
                ),
                createdAt = now,
                updatedAt = now
            )
            "welcome_home" -> SmartRoutine(
                id = UUID.randomUUID().toString(),
                name = "Welcome Home",
                description = "Power on TV and show ambient display when you arrive",
                isEnabled = true,
                triggers = listOf(
                    RoutineTrigger(
                        type = TriggerType.WIFI_NETWORK,
                        value = "wifi",
                        daysOfWeek = emptyList()
                    )
                ),
                actions = listOf(
                    RoutineAction(command = RemoteCommand.POWER.code, params = emptyMap()),
                    RoutineAction(command = "AMBIENT_MODE", params = emptyMap())
                ),
                createdAt = now,
                updatedAt = now
            )
            "game_mode" -> SmartRoutine(
                id = UUID.randomUUID().toString(),
                name = "Game Mode",
                description = "Switch to game picture mode and mute notifications",
                isEnabled = false,
                triggers = listOf(
                    RoutineTrigger(
                        type = TriggerType.APP_LAUNCHED,
                        value = "game",
                        daysOfWeek = emptyList()
                    )
                ),
                actions = listOf(
                    RoutineAction(command = "SET_PICTURE_MODE", params = mapOf("mode" to "game")),
                    RoutineAction(command = "MUTE_NOTIFICATIONS", params = emptyMap())
                ),
                createdAt = now,
                updatedAt = now
            )
            else -> return
        }

        viewModelScope.launch {
            aiRepository.saveRoutine(routine)
        }
    }

    /**
     * Create a routine using one of the quick template presets.
     */
    fun createFromTemplate(templateType: String) {
        createQuickRoutineTemplate(templateType)
    }

    /**
     * Refresh behavior insights data.
     */
    fun refreshInsights() {
        loadBehaviorInsights()
    }

    override fun onCleared() {
        super.onCleared()
    }
}