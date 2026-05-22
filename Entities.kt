package com.antigravity.os.remote.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.antigravity.os.remote.domain.model.DeviceCapabilities
import com.antigravity.os.remote.domain.model.DeviceType
import com.antigravity.os.remote.domain.model.ServicePorts

/**
 * Room entity for persisting TV device information locally.
 * Enables offline device list and fast reconnection.
 */
@Entity(tableName = "tv_devices")
data class TvDeviceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val customName: String?,
    val ipAddress: String,
    val port: Int,
    val macAddress: String?,
    val deviceType: DeviceType,
    val manufacturer: String,
    val model: String,
    val osVersion: String,
    val castVersion: String?,
    val isPaired: Boolean,
    val pairingCode: String?,
    val lastConnected: Long,
    val isFavorite: Boolean,
    val signalStrength: Int,
    val remoteControlPort: Int,
    val webSocketPort: Int,
    val googleCastPort: Int,
    val dlnaPort: Int,
    val httpPort: Int,
    val httpsPort: Int,
    val adbPort: Int,
    val supportsVoiceSearch: Boolean,
    val supportsKeyboard: Boolean,
    val supportsGameController: Boolean,
    val supportsBluetooth: Boolean,
    val supports4k: Boolean,
    val supportsHDR: Boolean,
    val supportsDolbyAtmos: Boolean,
    val supportsScreenMirroring: Boolean,
    val supportsAppLaunch: Boolean,
    val supportsVolumeControl: Boolean,
    val supportsPowerControl: Boolean,
    val supportsTextInput: Boolean,
    val supportsMouseMode: Boolean,
    val maxTouches: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Room entity for storing user behavior data locally.
 * Used by the AI system to learn user patterns.
 */
@Entity(tableName = "user_behaviors")
data class UserBehaviorEntity(
    @PrimaryKey
    val id: String,
    val actionType: String,
    val deviceId: String?,
    val timestamp: Long,
    val dayOfWeek: Int,
    val hourOfDay: Int,
    val duration: Long,
    val context: String?,
    val frequency: Int
)

/**
 * Room entity for smart automation routines.
 */
@Entity(tableName = "smart_routines")
data class SmartRoutineEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val triggersJson: String,  // JSON serialized List<RoutineTrigger>
    val actionsJson: String,   // JSON serialized List<RoutineAction>
    val isEnabled: Boolean,
    val lastExecuted: Long?,
    val timesExecuted: Int,
    val createdAt: Long,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Room entity for app preferences/settings.
 */
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey
    val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Room entity for stored voice commands history.
 */
@Entity(tableName = "voice_history")
data class VoiceHistoryEntity(
    @PrimaryKey
    val id: String,
    val query: String,
    val response: String?,
    val confidence: Float,
    val timestamp: Long,
    val deviceId: String?,
    val category: String
)