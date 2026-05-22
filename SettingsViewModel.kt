package com.antigravity.os.remote.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.local.dao.AppSettingsDao
import com.antigravity.os.remote.data.local.entity.AppSettingsEntity
import com.antigravity.os.remote.data.network.pairing.PairingManager
import com.antigravity.os.remote.data.repository.AiRepository
import com.antigravity.os.remote.data.repository.DeviceRepository
import com.antigravity.os.remote.domain.model.SmartRoutine
import com.antigravity.os.remote.domain.model.TvDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Settings & Device Management screen.
 *
 * Manages app preferences (haptics, biometrics, connectivity,
 * voice/AI settings) and paired device CRUD operations.
 * Persists settings via [AppSettingsDao].
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val aiRepository: AiRepository,
    private val pairingManager: PairingManager,
    private val settingsDao: AppSettingsDao
) : ViewModel() {

    // === Paired Devices ===
    val pairedDevices: StateFlow<List<TvDevice>> = deviceRepository.getPairedDevices()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // === Active Routines ===
    val activeRoutines: StateFlow<List<SmartRoutine>> = aiRepository.getEnabledRoutines()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // === App Version ===
    val appVersion = MutableStateFlow("1.0.0")

    // === Toggle States (loaded from DataStore/database) ===
    private val _hapticEnabled = MutableStateFlow(true)
    val hapticEnabled: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(false)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _autoConnect = MutableStateFlow(true)
    val autoConnect: StateFlow<Boolean> = _autoConnect.asStateFlow()

    private val _keepAliveService = MutableStateFlow(true)
    val keepAliveService: StateFlow<Boolean> = _keepAliveService.asStateFlow()

    private val _voiceWakeEnabled = MutableStateFlow(false)
    val voiceWakeEnabled: StateFlow<Boolean> = _voiceWakeEnabled.asStateFlow()

    private val _aiSuggestionsEnabled = MutableStateFlow(true)
    val aiSuggestionsEnabled: StateFlow<Boolean> = _aiSuggestionsEnabled.asStateFlow()

    // === Navigation Events ===
    private val _navigateToRoutines = MutableStateFlow(false)
    val navigateToRoutines: StateFlow<Boolean> = _navigateToRoutines.asStateFlow()

    private val _navigateToDiscovery = MutableStateFlow(false)
    val navigateToDiscovery: StateFlow<Boolean> = _navigateToDiscovery.asStateFlow()

    init {
        loadSettings()
    }

    /**
     * Load all user preference settings from the database.
     */
    private fun loadSettings() {
        viewModelScope.launch {
            settingsDao.getAllSettings()
                .catch { emit(emptyList()) }
                .collect { settings ->
                    settings.forEach { setting ->
                        when (setting.key) {
                            "haptic_enabled" -> _hapticEnabled.value = setting.value.toBoolean()
                            "biometric_enabled" -> _biometricEnabled.value = setting.value.toBoolean()
                            "auto_connect" -> _autoConnect.value = setting.value.toBoolean()
                            "keep_alive" -> _keepAliveService.value = setting.value.toBoolean()
                            "voice_wake" -> _voiceWakeEnabled.value = setting.value.toBoolean()
                            "ai_suggestions" -> _aiSuggestionsEnabled.value = setting.value.toBoolean()
                        }
                    }
                }
        }
    }

    /**
     * Save a single boolean setting preference.
     */
    private fun saveSetting(key: String, value: Boolean) {
        viewModelScope.launch {
            settingsDao.setSetting(
                AppSettingsEntity(
                    key = key,
                    value = value.toString()
                )
            )
        }
    }

    // === Toggle Handlers ===

    fun onHapticToggle(enabled: Boolean) {
        _hapticEnabled.value = enabled
        saveSetting("haptic_enabled", enabled)
    }

    fun onBiometricToggle(enabled: Boolean) {
        _biometricEnabled.value = enabled
        saveSetting("biometric_enabled", enabled)
    }

    fun onAutoConnectToggle(enabled: Boolean) {
        _autoConnect.value = enabled
        saveSetting("auto_connect", enabled)
    }

    fun onKeepAliveToggle(enabled: Boolean) {
        _keepAliveService.value = enabled
        saveSetting("keep_alive", enabled)
    }

    fun onVoiceWakeToggle(enabled: Boolean) {
        _voiceWakeEnabled.value = enabled
        saveSetting("voice_wake", enabled)
    }

    fun onAiSuggestionsToggle(enabled: Boolean) {
        _aiSuggestionsEnabled.value = enabled
        saveSetting("ai_suggestions", enabled)
    }

    // === Device Management ===

    fun onDeviceSelected(device: TvDevice) {
        // Navigate to device detail or connect
    }

    fun onUnpairDevice(device: TvDevice) {
        viewModelScope.launch {
            pairingManager.unpairDevice(device.id)
        }
    }

    fun onRenameDevice(device: TvDevice, newName: String) {
        viewModelScope.launch {
            deviceRepository.renameDevice(device.id, newName)
        }
    }

    fun onToggleFavorite(device: TvDevice) {
        viewModelScope.launch {
            deviceRepository.toggleFavorite(device.id, !device.isFavorite)
        }
    }

    // === Data Clearing ===

    fun onClearVoiceHistory() {
        viewModelScope.launch {
            // Delegate to AiRepository cleanup
            aiRepository.cleanOldBehaviorData(System.currentTimeMillis())
        }
    }

    fun onClearBehaviorData() {
        viewModelScope.launch {
            aiRepository.cleanOldBehaviorData(System.currentTimeMillis())
        }
    }

    // === Navigation ===

    fun onNavigateToRoutines() {
        _navigateToRoutines.value = true
    }

    fun onBack() {
        // Handled by NavController
    }

    fun onNavigationConsumed() {
        _navigateToRoutines.value = false
        _navigateToDiscovery.value = false
    }
}