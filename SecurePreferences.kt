package com.antigravity.os.remote.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Encrypted preference store for sensitive user data using
 * Jetpack DataStore (automatically encrypted on Android 10+ with
 * file-based encryption).
 *
 * Manages security-related settings such as biometric lock,
 * auto-connect preferences, and the master pairing token.
 */
@Singleton
class SecurePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
        name = "antigravity_secure_prefs"
    )

    // --- Preference Keys ---

    private object Keys {
        val BIOMETRIC_LOCK_ENABLED = booleanPreferencesKey("biometric_lock_enabled")
        val AUTO_CONNECT_ENABLED = booleanPreferencesKey("auto_connect_enabled")
        val KEEP_ALIVE_ENABLED = booleanPreferencesKey("keep_alive_enabled")
        val VOICE_WAKE_ENABLED = booleanPreferencesKey("voice_wake_enabled")
        val AI_SUGGESTIONS_ENABLED = booleanPreferencesKey("ai_suggestions_enabled")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val MASTER_PAIRING_TOKEN = stringPreferencesKey("master_pairing_token")
        val ENCRYPTED_SESSION_KEY = stringPreferencesKey("encrypted_session_key")
        val LAST_CONNECTED_DEVICE_ID = stringPreferencesKey("last_connected_device_id")
    }

    // --- Boolean Preferences ---

    val isBiometricLockEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.BIOMETRIC_LOCK_ENABLED] ?: false }

    val isAutoConnectEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.AUTO_CONNECT_ENABLED] ?: true }

    val isKeepAliveEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.KEEP_ALIVE_ENABLED] ?: true }

    val isVoiceWakeEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.VOICE_WAKE_ENABLED] ?: false }

    val isAiSuggestionsEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.AI_SUGGESTIONS_ENABLED] ?: true }

    val isHapticFeedbackEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.HAPTIC_FEEDBACK_ENABLED] ?: true }

    // --- String Preferences ---

    val masterPairingToken: Flow<String?> =
        context.dataStore.data.map { it[Keys.MASTER_PAIRING_TOKEN] }

    val encryptedSessionKey: Flow<String?> =
        context.dataStore.data.map { it[Keys.ENCRYPTED_SESSION_KEY] }

    val lastConnectedDeviceId: Flow<String?> =
        context.dataStore.data.map { it[Keys.LAST_CONNECTED_DEVICE_ID] }

    // --- Setters ---

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_LOCK_ENABLED] = enabled }
    }

    suspend fun setAutoConnectEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_CONNECT_ENABLED] = enabled }
    }

    suspend fun setKeepAliveEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_ALIVE_ENABLED] = enabled }
    }

    suspend fun setVoiceWakeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_WAKE_ENABLED] = enabled }
    }

    suspend fun setAiSuggestionsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AI_SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK_ENABLED] = enabled }
    }

    suspend fun setMasterPairingToken(token: String) {
        context.dataStore.edit { it[Keys.MASTER_PAIRING_TOKEN] = token }
    }

    suspend fun setEncryptedSessionKey(key: String) {
        context.dataStore.edit { it[Keys.ENCRYPTED_SESSION_KEY] = key }
    }

    suspend fun setLastConnectedDeviceId(deviceId: String) {
        context.dataStore.edit { it[Keys.LAST_CONNECTED_DEVICE_ID] = deviceId }
    }

    suspend fun clearLastConnectedDeviceId() {
        context.dataStore.edit { it.remove(Keys.LAST_CONNECTED_DEVICE_ID) }
    }

    // --- Convenience: Get single values (non-reactive) ---

    suspend fun getBiometricLockEnabledOnce(): Boolean =
        context.dataStore.data.first()[Keys.BIOMETRIC_LOCK_ENABLED] ?: false

    suspend fun getMasterPairingTokenOnce(): String? =
        context.dataStore.data.first()[Keys.MASTER_PAIRING_TOKEN]

    /**
     * Clear all security-sensitive data (pairing tokens, session keys).
     * Does NOT clear user preferences like auto-connect or haptic feedback.
     */
    suspend fun clearSecureData() {
        context.dataStore.edit {
            it.remove(Keys.MASTER_PAIRING_TOKEN)
            it.remove(Keys.ENCRYPTED_SESSION_KEY)
            it.remove(Keys.LAST_CONNECTED_DEVICE_ID)
        }
        Timber.d("Secure preferences cleared")
    }
}