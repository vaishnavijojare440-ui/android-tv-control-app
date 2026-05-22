package com.antigravity.os.remote

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

/**
 * Anti-Gravity OS Remote Application
 *
 * Initializes Hilt dependency injection, Timber logging, and
 * WorkManager configuration for background tasks like periodic
 * device discovery and connection keep-alive.
 *
 * Reference: [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml:54) `android:name=".AntiGravityApplication"`
 */
@HiltAndroidApp
class AntiGravityApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        instance = this
        initializeLogging()
    }

    // --- WorkManager Configuration ---

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    // --- Private Helpers ---

    private fun initializeLogging() {
        if (com.antigravity.os.remote.BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }

    companion object {
        lateinit var instance: AntiGravityApplication
            private set
    }
}