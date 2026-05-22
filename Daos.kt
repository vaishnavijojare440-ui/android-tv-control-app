package com.antigravity.os.remote.data.local.dao

import androidx.room.*
import com.antigravity.os.remote.data.local.entity.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for TV device persistence.
 * Provides reactive Flow-based queries for the UI layer.
 */
@Dao
interface TvDeviceDao {
    
    @Query("SELECT * FROM tv_devices ORDER BY lastConnected DESC")
    fun getAllDevices(): Flow<List<TvDeviceEntity>>
    
    @Query("SELECT * FROM tv_devices WHERE isPaired = 1 ORDER BY lastConnected DESC")
    fun getPairedDevices(): Flow<List<TvDeviceEntity>>
    
    @Query("SELECT * FROM tv_devices WHERE isFavorite = 1 ORDER BY lastConnected DESC")
    fun getFavoriteDevices(): Flow<List<TvDeviceEntity>>
    
    @Query("SELECT * FROM tv_devices WHERE id = :deviceId")
    suspend fun getDeviceById(deviceId: String): TvDeviceEntity?
    
    @Query("SELECT * FROM tv_devices WHERE ipAddress = :ipAddress LIMIT 1")
    suspend fun getDeviceByIp(ipAddress: String): TvDeviceEntity?
    
    @Query("SELECT * FROM tv_devices WHERE macAddress = :macAddress LIMIT 1")
    suspend fun getDeviceByMac(macAddress: String): TvDeviceEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: TvDeviceEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevices(devices: List<TvDeviceEntity>)
    
    @Update
    suspend fun updateDevice(device: TvDeviceEntity)
    
    @Delete
    suspend fun deleteDevice(device: TvDeviceEntity)
    
    @Query("DELETE FROM tv_devices WHERE id = :deviceId")
    suspend fun deleteDeviceById(deviceId: String)
    
    @Query("DELETE FROM tv_devices")
    suspend fun deleteAllDevices()
    
    @Query("UPDATE tv_devices SET isPaired = :isPaired, pairingCode = :pairingCode WHERE id = :deviceId")
    suspend fun updatePairing(deviceId: String, isPaired: Boolean, pairingCode: String?)
    
    @Query("UPDATE tv_devices SET lastConnected = :timestamp WHERE id = :deviceId")
    suspend fun updateLastConnected(deviceId: String, timestamp: Long = System.currentTimeMillis())
    
    @Query("UPDATE tv_devices SET customName = :customName WHERE id = :deviceId")
    suspend fun updateCustomName(deviceId: String, customName: String)
    
    @Query("UPDATE tv_devices SET isFavorite = :isFavorite WHERE id = :deviceId")
    suspend fun toggleFavorite(deviceId: String, isFavorite: Boolean)
    
    @Query("SELECT COUNT(*) FROM tv_devices")
    suspend fun getDeviceCount(): Int
}

/**
 * DAO for user behavior tracking (AI learning).
 */
@Dao
interface UserBehaviorDao {
    
    @Query("SELECT * FROM user_behaviors ORDER BY timestamp DESC")
    fun getAllBehaviors(): Flow<List<UserBehaviorEntity>>
    
    @Query("SELECT * FROM user_behaviors WHERE actionType = :actionType ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getBehaviorsByType(actionType: String, limit: Int = 50): List<UserBehaviorEntity>
    
    @Query("""
        SELECT actionType, COUNT(*) as frequency 
        FROM user_behaviors 
        WHERE timestamp > :sinceTimestamp 
        GROUP BY actionType 
        ORDER BY frequency DESC 
        LIMIT :limit
    """)
    suspend fun getTopActions(sinceTimestamp: Long, limit: Int = 10): List<ActionFrequency>
    
    @Query("""
        SELECT hourOfDay, COUNT(*) as frequency 
        FROM user_behaviors 
        WHERE actionType = :actionType AND timestamp > :sinceTimestamp
        GROUP BY hourOfDay 
        ORDER BY frequency DESC
    """)
    suspend fun getActionTimeDistribution(actionType: String, sinceTimestamp: Long): List<TimeFrequency>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBehavior(behavior: UserBehaviorEntity)
    
    @Query("DELETE FROM user_behaviors WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldBehaviors(beforeTimestamp: Long)
    
    @Query("SELECT COUNT(*) FROM user_behaviors")
    suspend fun getBehaviorCount(): Int
}

/**
 * DAO for smart routines.
 */
@Dao
interface SmartRoutineDao {
    
    @Query("SELECT * FROM smart_routines ORDER BY createdAt DESC")
    fun getAllRoutines(): Flow<List<SmartRoutineEntity>>
    
    @Query("SELECT * FROM smart_routines WHERE isEnabled = 1 ORDER BY createdAt DESC")
    fun getEnabledRoutines(): Flow<List<SmartRoutineEntity>>
    
    @Query("SELECT * FROM smart_routines WHERE id = :routineId")
    suspend fun getRoutineById(routineId: String): SmartRoutineEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: SmartRoutineEntity)
    
    @Update
    suspend fun updateRoutine(routine: SmartRoutineEntity)
    
    @Delete
    suspend fun deleteRoutine(routine: SmartRoutineEntity)
    
    @Query("UPDATE smart_routines SET isEnabled = :isEnabled WHERE id = :routineId")
    suspend fun toggleRoutine(routineId: String, isEnabled: Boolean)
    
    @Query("UPDATE smart_routines SET timesExecuted = timesExecuted + 1, lastExecuted = :timestamp WHERE id = :routineId")
    suspend fun incrementExecution(routineId: String, timestamp: Long = System.currentTimeMillis())
}

/**
 * DAO for app settings.
 */
@Dao
interface AppSettingsDao {
    
    @Query("SELECT * FROM app_settings WHERE `key` = :key")
    suspend fun getSetting(key: String): AppSettingsEntity?
    
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSettingsEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(setting: AppSettingsEntity)
    
    @Query("DELETE FROM app_settings WHERE `key` = :key")
    suspend fun deleteSetting(key: String)
}

/**
 * DAO for voice command history.
 */
@Dao
interface VoiceHistoryDao {
    
    @Query("SELECT * FROM voice_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<VoiceHistoryEntity>>
    
    @Query("SELECT * FROM voice_history ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentHistory(limit: Int = 20): List<VoiceHistoryEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: VoiceHistoryEntity)
    
    @Query("DELETE FROM voice_history WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldEntries(beforeTimestamp: Long)
    
    @Query("DELETE FROM voice_history")
    suspend fun clearHistory()
}

/**
 * Result classes for aggregated queries.
 */
data class ActionFrequency(
    val actionType: String,
    val frequency: Int
)

data class TimeFrequency(
    val hourOfDay: Int,
    val frequency: Int
)