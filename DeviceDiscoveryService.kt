package com.antigravity.os.remote.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Background service that periodically scans for TV devices
 * using NSD / mDNS even when the app is in the background.
 *
 * Reference: [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml:85)
 */
@AndroidEntryPoint
class DeviceDiscoveryService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("DeviceDiscoveryService started")
        // TODO: Initialize NsdManager and begin periodic scanning
        return START_STICKY
    }

    override fun onDestroy() {
        Timber.d("DeviceDiscoveryService destroyed")
        super.onDestroy()
    }
}