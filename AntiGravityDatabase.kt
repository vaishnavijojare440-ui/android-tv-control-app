package com.antigravity.os.remote.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.antigravity.os.remote.data.local.dao.*
import com.antigravity.os.remote.data.local.entity.*

/**
 * Room Database for Anti-Gravity OS Remote.
 * 
 * Stores:
 * - Paired and discovered TV devices
 * - User behavior data for AI learning
 * - Smart automation routines
 * - App settings/preferences
 * - Voice command history
 */
@Database(
    entities = [
        TvDeviceEntity::class,
        UserBehaviorEntity::class,
        SmartRoutineEntity::class,
        AppSettingsEntity::class,
        VoiceHistoryEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AntiGravityDatabase : RoomDatabase() {

    abstract fun tvDeviceDao(): TvDeviceDao
    abstract fun userBehaviorDao(): UserBehaviorDao
    abstract fun smartRoutineDao(): SmartRoutineDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun voiceHistoryDao(): VoiceHistoryDao

    companion object {
        const val DATABASE_NAME = "antigravity_os_database"
    }
}