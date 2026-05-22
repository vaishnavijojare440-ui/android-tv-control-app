package com.antigravity.os.remote.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

/**
 * Foreground service that maintains a persistent WebSocket
 * connection to the paired TV device, ensuring real-time
 * communication even when the app is backgrounded.
 *
 * Reference: [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml:91)
 */
@AndroidEntryPoint
class WebSocketConnectionService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("WebSocketConnectionService started")
        // TODO: Start foreground notification, manage WebSocket lifecycle
        return START_STICKY
    }

    override fun onDestroy() {
        Timber.d("WebSocketConnectionService destroyed")
        super.onDestroy()
    }
}