package com.antigravity.os.remote.data.repository

import com.antigravity.os.remote.data.local.dao.*
import com.antigravity.os.remote.data.local.entity.*
import com.antigravity.os.remote.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central repository for TV device management.
 * Bridges local database, network discovery, and pairing.
 */
@Singleton
class DeviceRepository @Inject constructor(
    private val deviceDao: TvDeviceDao
) {
    /**
     * Get all saved devices (paired + discovered).
     */
    fun getAllDevices(): Flow<List<TvDevice>> {
        return deviceDao.getAllDevices().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    /**
     * Get only paired devices.
     */
    fun getPairedDevices(): Flow<List<TvDevice>> {
        return deviceDao.getPairedDevices().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    /**
     * Get favorite devices.
     */
    fun getFavoriteDevices(): Flow<List<TvDevice>> {
        return deviceDao.getFavoriteDevices().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    /**
     * Get a specific device by ID.
     */
    suspend fun getDeviceById(deviceId: String): TvDevice? {
        return deviceDao.getDeviceById(deviceId)?.toDomainModel()
    }

    /**
     * Find device by IP address.
     */
    suspend fun getDeviceByIp(ipAddress: String): TvDevice? {
        return deviceDao.getDeviceByIp(ipAddress)?.toDomainModel()
    }

    /**
     * Save or update a device.
     */
    suspend fun saveDevice(device: TvDevice) {
        deviceDao.insertDevice(device.toEntity())
    }

    /**
     * Save multiple devices at once.
     */
    suspend fun saveDevices(devices: List<TvDevice>) {
        deviceDao.insertDevices(devices.map { it.toEntity() })
    }

    /**
     * Delete a device.
     */
    suspend fun deleteDevice(deviceId: String) {
        deviceDao.deleteDeviceById(deviceId)
    }

    /**
     * Rename a device with custom name.
     */
    suspend fun renameDevice(deviceId: String, customName: String) {
        deviceDao.updateCustomName(deviceId, customName)
    }

    /**
     * Toggle favorite status.
     */
    suspend fun toggleFavorite(deviceId: String, isFavorite: Boolean) {
        deviceDao.toggleFavorite(deviceId, isFavorite)
    }

    /**
     * Update last connected timestamp.
     */
    suspend fun updateLastConnected(deviceId: String) {
        deviceDao.updateLastConnected(deviceId)
    }

    /**
     * Get total device count.
     */
    suspend fun getDeviceCount(): Int = deviceDao.getDeviceCount()
}

/**
 * Repository for AI-powered features.
 * Manages user behavior learning and smart routines.
 */
@Singleton
class AiRepository @Inject constructor(
    private val behaviorDao: UserBehaviorDao,
    private val routineDao: SmartRoutineDao,
    private val voiceDao: VoiceHistoryDao
) {
    // === User Behavior Tracking ===
    
    fun getAllBehaviors(): Flow<List<UserBehaviorData>> {
        return behaviorDao.getAllBehaviors().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun trackAction(action: UserBehaviorData) {
        behaviorDao.insertBehavior(action.toEntity())
    }

    suspend fun getTopActions(sinceTimestamp: Long, limit: Int = 10): List<ActionFrequency> {
        return behaviorDao.getTopActions(sinceTimestamp, limit)
    }

    suspend fun getActionTimeDistribution(actionType: String, sinceTimestamp: Long): List<TimeFrequency> {
        return behaviorDao.getActionTimeDistribution(actionType, sinceTimestamp)
    }

    suspend fun cleanOldBehaviorData(beforeTimestamp: Long) {
        behaviorDao.deleteOldBehaviors(beforeTimestamp)
    }

    suspend fun getBehaviorCount(): Int = behaviorDao.getBehaviorCount()

    // === Smart Routines ===
    
    fun getAllRoutines(): Flow<List<SmartRoutine>> {
        return routineDao.getAllRoutines().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    fun getEnabledRoutines(): Flow<List<SmartRoutine>> {
        return routineDao.getEnabledRoutines().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun saveRoutine(routine: SmartRoutine) {
        routineDao.insertRoutine(routine.toEntity())
    }

    suspend fun deleteRoutine(routineId: String) {
        val routine = routineDao.getRoutineById(routineId)
        routine?.let { routineDao.deleteRoutine(it) }
    }

    suspend fun toggleRoutine(routineId: String, isEnabled: Boolean) {
        routineDao.toggleRoutine(routineId, isEnabled)
    }

    suspend fun incrementRoutineExecution(routineId: String) {
        routineDao.incrementExecution(routineId)
    }

    // === Voice History ===
    
    fun getVoiceHistory(): Flow<List<VoiceCommand>> {
        return voiceDao.getAllHistory().map { entities ->
            entities.map {
                VoiceCommand(
                    query = it.query,
                    confidence = it.confidence,
                    action = VoiceAction.SEARCH
                )
            }
        }
    }

    suspend fun saveVoiceEntry(voice: VoiceCommand, deviceId: String?) {
        voiceDao.insertEntry(VoiceHistoryEntity(
            id = java.util.UUID.randomUUID().toString(),
            query = voice.query,
            response = null,
            confidence = voice.confidence,
            timestamp = System.currentTimeMillis(),
            deviceId = deviceId,
            category = voice.action.name
        ))
    }
}

/**
 * Extension functions for mapping between domain and entity models.
 */

// TvDevice <-> TvDeviceEntity
fun TvDeviceEntity.toDomainModel() = TvDevice(
    id = id,
    name = name,
    customName = customName,
    ipAddress = ipAddress,
    port = port,
    macAddress = macAddress,
    deviceType = deviceType,
    manufacturer = manufacturer,
    model = model,
    osVersion = osVersion,
    castVersion = castVersion,
    isPaired = isPaired,
    pairingCode = pairingCode,
    lastConnected = lastConnected,
    isFavorite = isFavorite,
    signalStrength = signalStrength,
    servicePorts = ServicePorts(
        remoteControl = remoteControlPort,
        webSocket = webSocketPort,
        googleCast = googleCastPort,
        dlna = dlnaPort,
        http = httpPort,
        https = httpsPort,
        adb = adbPort
    ),
    capabilities = DeviceCapabilities(
        supportsVoiceSearch = supportsVoiceSearch,
        supportsKeyboard = supportsKeyboard,
        supportsGameController = supportsGameController,
        supportsBluetooth = supportsBluetooth,
        supports4k = supports4k,
        supportsHDR = supportsHDR,
        supportsDolbyAtmos = supportsDolbyAtmos,
        supportsScreenMirroring = supportsScreenMirroring,
        supportsAppLaunch = supportsAppLaunch,
        supportsVolumeControl = supportsVolumeControl,
        supportsPowerControl = supportsPowerControl,
        supportsTextInput = supportsTextInput,
        supportsMouseMode = supportsMouseMode,
        maxTouches = maxTouches
    )
)

fun TvDevice.toEntity() = TvDeviceEntity(
    id = id,
    name = name,
    customName = customName,
    ipAddress = ipAddress,
    port = port,
    macAddress = macAddress,
    deviceType = deviceType,
    manufacturer = manufacturer,
    model = model,
    osVersion = osVersion,
    castVersion = castVersion,
    isPaired = isPaired,
    pairingCode = pairingCode,
    lastConnected = lastConnected,
    isFavorite = isFavorite,
    signalStrength = signalStrength,
    remoteControlPort = servicePorts.remoteControl,
    webSocketPort = servicePorts.webSocket,
    googleCastPort = servicePorts.googleCast,
    dlnaPort = servicePorts.dlna,
    httpPort = servicePorts.http,
    httpsPort = servicePorts.https,
    adbPort = servicePorts.adb,
    supportsVoiceSearch = capabilities.supportsVoiceSearch,
    supportsKeyboard = capabilities.supportsKeyboard,
    supportsGameController = capabilities.supportsGameController,
    supportsBluetooth = capabilities.supportsBluetooth,
    supports4k = capabilities.supports4k,
    supportsHDR = capabilities.supportsHDR,
    supportsDolbyAtmos = capabilities.supportsDolbyAtmos,
    supportsScreenMirroring = capabilities.supportsScreenMirroring,
    supportsAppLaunch = capabilities.supportsAppLaunch,
    supportsVolumeControl = capabilities.supportsVolumeControl,
    supportsPowerControl = capabilities.supportsPowerControl,
    supportsTextInput = capabilities.supportsTextInput,
    supportsMouseMode = capabilities.supportsMouseMode,
    maxTouches = capabilities.maxTouches
)

// UserBehavior <-> UserBehaviorEntity
fun UserBehaviorEntity.toDomainModel() = UserBehaviorData(
    id = id,
    actionType = actionType,
    deviceId = deviceId,
    timestamp = timestamp,
    dayOfWeek = dayOfWeek,
    hourOfDay = hourOfDay,
    duration = duration,
    context = context,
    frequency = frequency
)

fun UserBehaviorData.toEntity() = UserBehaviorEntity(
    id = id,
    actionType = actionType,
    deviceId = deviceId,
    timestamp = timestamp,
    dayOfWeek = dayOfWeek,
    hourOfDay = hourOfDay,
    duration = duration,
    context = context,
    frequency = frequency
)

// SmartRoutine <-> SmartRoutineEntity
fun SmartRoutineEntity.toDomainModel() = SmartRoutine(
    id = id,
    name = name,
    description = description,
    icon = icon,
    triggers = emptyList(), // Would deserialize from triggersJson
    actions = emptyList(),   // Would deserialize from actionsJson
    isEnabled = isEnabled,
    lastExecuted = lastExecuted,
    timesExecuted = timesExecuted,
    createdAt = createdAt
)

fun SmartRoutine.toEntity() = SmartRoutineEntity(
    id = id,
    name = name,
    description = description,
    icon = icon,
    triggersJson = "[]",  // Would serialize triggers
    actionsJson = "[]",    // Would serialize actions
    isEnabled = isEnabled,
    lastExecuted = lastExecuted,
    timesExecuted = timesExecuted,
    createdAt = createdAt
)