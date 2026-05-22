package com.antigravity.os.remote.di

import android.content.Context
import androidx.room.Room
import com.antigravity.os.remote.data.local.AntiGravityDatabase
import com.antigravity.os.remote.data.local.dao.*
import com.antigravity.os.remote.data.network.discovery.DeviceDiscoveryManager
import com.antigravity.os.remote.data.network.pairing.PairingManager
import com.antigravity.os.remote.data.network.websocket.WebSocketManager
import com.antigravity.os.remote.data.repository.AiRepository
import com.antigravity.os.remote.data.repository.DeviceRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt Dependency Injection Module.
 * 
 * Provides all application-wide singletons and dependencies
 * for the Anti-Gravity OS Remote architecture.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ===== Network =====

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .serializeNulls()
            .create()
    }

    @Provides
    @Singleton
    fun provideWebSocketManager(gson: Gson): WebSocketManager {
        return WebSocketManager(gson)
    }

    @Provides
    @Singleton
    fun provideDeviceDiscoveryManager(
        @ApplicationContext context: Context
    ): DeviceDiscoveryManager {
        return DeviceDiscoveryManager(context)
    }

    @Provides
    @Singleton
    fun providePairingManager(
        @ApplicationContext context: Context,
        deviceDao: TvDeviceDao,
        webSocketManager: WebSocketManager,
        gson: Gson
    ): PairingManager {
        return PairingManager(context, deviceDao, webSocketManager, gson)
    }

    // ===== Database =====

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AntiGravityDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AntiGravityDatabase::class.java,
            AntiGravityDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideTvDeviceDao(db: AntiGravityDatabase): TvDeviceDao {
        return db.tvDeviceDao()
    }

    @Provides
    @Singleton
    fun provideUserBehaviorDao(db: AntiGravityDatabase): UserBehaviorDao {
        return db.userBehaviorDao()
    }

    @Provides
    @Singleton
    fun provideSmartRoutineDao(db: AntiGravityDatabase): SmartRoutineDao {
        return db.smartRoutineDao()
    }

    @Provides
    @Singleton
    fun provideAppSettingsDao(db: AntiGravityDatabase): AppSettingsDao {
        return db.appSettingsDao()
    }

    @Provides
    @Singleton
    fun provideVoiceHistoryDao(db: AntiGravityDatabase): VoiceHistoryDao {
        return db.voiceHistoryDao()
    }

    // ===== Repositories =====

    @Provides
    @Singleton
    fun provideDeviceRepository(deviceDao: TvDeviceDao): DeviceRepository {
        return DeviceRepository(deviceDao)
    }

    @Provides
    @Singleton
    fun provideAiRepository(
        behaviorDao: UserBehaviorDao,
        routineDao: SmartRoutineDao,
        voiceDao: VoiceHistoryDao
    ): AiRepository {
        return AiRepository(behaviorDao, routineDao, voiceDao)
    }
}