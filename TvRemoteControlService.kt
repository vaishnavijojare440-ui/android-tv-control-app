package com.antigravity.os.remote.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Foreground service that maintains the WebSocket connection and
 * handles incoming remote control commands from the notification
 * tile and media session.
 *
 * Reference: [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml:78)
 */
@AndroidEntryPoint
class TvRemoteControlService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("TvRemoteControlService started")
        // TODO: Start foreground notification, initialize media session
        return START_STICKY
    }

    override fun onDestroy() {
        Timber.d("TvRemoteControlService destroyed")
        super.onDestroy()
    }
}