package com.antigravity.os.remote.data.network.websocket

import android.util.Log
import com.antigravity.os.remote.domain.model.*
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.*
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.*

/**
 * WebSocket Manager for real-time TV communication.
 * 
 * Implements the Android TV Remote protocol over WebSocket.
 * Handles connection lifecycle, command dispatch, heartbeat,
 * automatic reconnection, and secure TLS communication.
 * 
 * Protocol reference: https://developers.google.com/cast/docs/reference/messages
 */
@Singleton
class WebSocketManager @Inject constructor(
    private val gson: Gson
) {
    companion object {
        private const val TAG = "WebSocketManager"
        private const val HEARTBEAT_INTERVAL_MS = 15_000L
        private const val RECONNECT_DELAY_MS = 3_000L
        private const val MAX_RECONNECT_ATTEMPTS = 5
        private const val CONNECTION_TIMEOUT_MS = 10_000L
    }

    private var webSocket: WebSocket? = null
    private var okHttpClient: OkHttpClient? = null
    private var currentDevice: TvDevice? = null
    private var reconnectJob: Job? = null
    private var heartbeatJob: Job? = null
    private var reconnectAttempts = 0
    
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _connectionState = MutableStateFlow(ConnectionState())
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<TvMessage>(replay = 0)
    val incomingMessages: SharedFlow<TvMessage> = _incomingMessages.asSharedFlow()

    private val _commandQueue = Channel<Pair<RemoteCommand, Map<String, Any>?>>(Channel.BUFFERED)
    
    /**
     * Connect to a TV device via WebSocket.
     * Supports both secure (wss://) and unencrypted (ws://) connections.
     */
    fun connect(device: TvDevice, useSecure: Boolean = true) {
        currentDevice = device
        reconnectAttempts = 0
        
        val protocol = if (useSecure) "wss" else "ws"
        val url = "$protocol://${device.ipAddress}:${device.servicePorts.webSocket}"
        
        updateState(ConnectionStatus.CONNECTING, device.id)
        
        val client = createOkHttpClient(useSecure)
        okHttpClient = client
        
        val request = Request.Builder()
            .url(url)
            .addHeader("Origin", "package:com.antigravity.os.remote")
            .addHeader("User-Agent", "AntiGravity-OS-Remote/1.0")
            .build()

        webSocket = client.newWebSocket(request, createWebSocketListener())
        
        // Start heartbeat after connection
        startHeartbeat()
    }

    /**
     * Disconnect from the current TV.
     */
    fun disconnect() {
        heartbeatJob?.cancel()
        reconnectJob?.cancel()
        webSocket?.close(1000, "User disconnected")
        webSocket = null
        okHttpClient = null
        currentDevice = null
        updateState(ConnectionStatus.DISCONNECTED, null)
    }

    /**
     * Send a remote control command to the connected TV.
     */
    fun sendCommand(command: RemoteCommand, extraParams: Map<String, Any>? = null) {
        val message = createCommandMessage(command, extraParams)
        sendMessage(message)
    }

    /**
     * Send volume control command.
     */
    fun sendVolumeCommand(action: String, level: Int? = null) {
        val command = when (action.lowercase()) {
            "up" -> RemoteCommand.VOLUME_UP
            "down" -> RemoteCommand.VOLUME_DOWN
            "mute" -> RemoteCommand.MUTE
            else -> RemoteCommand.VOLUME_UP
        }
        
        val params = if (level != null) mapOf("level" to level) else emptyMap()
        val message = createCommandMessage(command, params)
        sendMessage(message)
    }

    /**
     * Send D-Pad navigation command.
     */
    fun sendDpadCommand(direction: String) {
        val command = when (direction.lowercase()) {
            "up" -> RemoteCommand.DPAD_UP
            "down" -> RemoteCommand.DPAD_DOWN
            "left" -> RemoteCommand.DPAD_LEFT
            "right" -> RemoteCommand.DPAD_RIGHT
            "center", "ok", "enter" -> RemoteCommand.DPAD_CENTER
            else -> RemoteCommand.DPAD_CENTER
        }
        sendCommand(command)
    }

    /**
     * Send touchpad input for gesture control.
     */
    fun sendTouchpadInput(input: TouchpadInput) {
        val message = JsonObject().apply {
            addProperty("type", "TOUCHPAD")
            addProperty("x", input.x)
            addProperty("y", input.y)
            addProperty("action", input.action.name)
            addProperty("pressure", input.pressure)
            addProperty("fingerCount", input.fingerCount)
            addProperty("timestamp", input.timestamp)
        }
        sendMessage(message.toString())
    }

    /**
     * Send text input for TV keyboard.
     */
    fun sendTextInput(textCommand: TextInputCommand) {
        val message = JsonObject().apply {
            addProperty("type", "TEXT_INPUT")
            addProperty("text", textCommand.text)
            addProperty("inputType", textCommand.inputType.name)
            textCommand.label?.let { addProperty("label", it) }
        }
        sendMessage(message.toString())
    }

    /**
     * Launch an app on the connected TV.
     */
    fun launchApp(appCommand: AppLaunchCommand) {
        val message = JsonObject().apply {
            addProperty("type", "LAUNCH_APP")
            addProperty("packageName", appCommand.packageName)
            addProperty("appName", appCommand.appName)
            appCommand.deepLink?.let { addProperty("deepLink", it) }
        }
        sendMessage(message.toString())
    }

    /**
     * Send voice command to TV.
     */
    fun sendVoiceCommand(voiceCommand: VoiceCommand) {
        val message = JsonObject().apply {
            addProperty("type", "VOICE_COMMAND")
            addProperty("query", voiceCommand.query)
            addProperty("locale", voiceCommand.locale)
            addProperty("confidence", voiceCommand.confidence)
            addProperty("action", voiceCommand.action.name)
        }
        sendMessage(message.toString())
    }

    /**
     * Send a raw message to the TV.
     */
    private fun sendMessage(message: String) {
        val ws = webSocket
        if (ws != null && _connectionState.value.status == ConnectionStatus.CONNECTED) {
            ws.send(message)
            Log.d(TAG, "Sent: $message")
        } else {
            Log.w(TAG, "Cannot send - not connected")
        }
    }

    /**
     * Ping the TV to check latency.
     */
    fun ping(): Long {
        val startTime = System.currentTimeMillis()
        val pingMessage = JsonObject().apply {
            addProperty("type", "PING")
            addProperty("timestamp", startTime)
        }
        sendMessage(pingMessage.toString())
        return startTime
    }

    // ===== PRIVATE METHODS =====

    private fun createOkHttpClient(useSecure: Boolean): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(CONNECTION_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS) // No timeout for WebSocket
            .writeTimeout(CONNECTION_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .pingInterval(HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS)
            .retryOnConnectionFailure(true)

        if (!useSecure) {
            // For local network, accept all certificates
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })

            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())
            
            builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            builder.hostnameVerifier { _, _ -> true }
        }

        return builder.build()
    }

    private fun createWebSocketListener(): WebSocketListener {
        return object : WebSocketListener() {
            
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected: ${response.message}")
                reconnectAttempts = 0
                updateState(ConnectionStatus.CONNECTED, currentDevice?.id)
                
                // Send initial handshake
                sendHandshake()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Received: $text")
                handleIncomingMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: $code - $reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code - $reason")
                updateState(ConnectionStatus.DISCONNECTED, null)
                attemptReconnect()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}", t)
                updateState(ConnectionStatus.ERROR, currentDevice?.id, t.message)
                attemptReconnect()
            }
        }
    }

    /**
     * Send Android TV Remote Protocol handshake.
     */
    private fun sendHandshake() {
        val handshake = JsonObject().apply {
            addProperty("type", "HANDSHAKE")
            addProperty("protocolVersion", "1.0")
            addProperty("clientName", "AntiGravity-OS-Remote")
            addProperty("clientVersion", "1.0.0")
            addProperty("platform", "android")
            addProperty("capabilities", "keyboard,touchpad,voice,mouse")
        }
        sendMessage(handshake.toString())
    }

    /**
     * Process incoming messages from TV.
     */
    private fun handleIncomingMessage(text: String) {
        try {
            val json = gson.fromJson(text, JsonObject::class.java)
            val type = json.get("type")?.asString ?: return

            when (type) {
                "PONG" -> {
                    val sentTime = json.get("timestamp")?.asLong ?: 0
                    val latency = System.currentTimeMillis() - sentTime
                    updateLatency(latency)
                }
                "HANDSHAKE_RESPONSE" -> {
                    val deviceInfo = json.getAsJsonObject("deviceInfo")
                    val protocolVersion = json.get("protocolVersion")?.asString
                    Log.d(TAG, "Handshake complete. TV protocol: $protocolVersion")
                }
                "PAIRING_RESPONSE" -> {
                    val success = json.get("success")?.asBoolean ?: false
                    val code = json.get("pairingCode")?.asString
                    if (success) {
                        updateState(ConnectionStatus.PAIRED, currentDevice?.id)
                    }
                }
                "KEY_EVENT" -> {
                    // TV sent a key event back - may be used for bidirectional control
                    Log.d(TAG, "Key event from TV: ${json.get("keyCode")}")
                }
                "VOLUME_CHANGED" -> {
                    val level = json.get("level")?.asInt
                    val muted = json.get("muted")?.asBoolean
                    Log.d(TAG, "Volume changed: level=$level, muted=$muted")
                }
                "DEVICE_STATUS" -> {
                    val batteryLevel = json.get("batteryLevel")?.asInt
                    if (batteryLevel != null) {
                        _connectionState.value = _connectionState.value.copy(batteryLevel = batteryLevel)
                    }
                }
                "ERROR" -> {
                    val errorMsg = json.get("message")?.asString ?: "Unknown error"
                    Log.e(TAG, "TV error: $errorMsg")
                    updateState(ConnectionStatus.ERROR, currentDevice?.id, errorMsg)
                }
                else -> {
                    // Forward unknown messages for custom handling
                    scope.launch {
                        _incomingMessages.emit(TvMessage(type = type, payload = json))
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing message: $text", e)
        }
    }

    /**
     * Create a protocol-compliant command message.
     */
    private fun createCommandMessage(
        command: RemoteCommand,
        extraParams: Map<String, Any>?
    ): String {
        val message = JsonObject().apply {
            addProperty("type", "KEY_EVENT")
            addProperty("command", command.code)
            addProperty("keyCode", command.keyCode)
            addProperty("timestamp", System.currentTimeMillis())
            
            extraParams?.forEach { (key, value) ->
                when (value) {
                    is String -> addProperty(key, value)
                    is Number -> addProperty(key, value)
                    is Boolean -> addProperty(key, value)
                    else -> addProperty(key, value.toString())
                }
            }
        }
        return message.toString()
    }

    /**
     * Start periodic heartbeat to keep connection alive.
     */
    private fun startHeartbeat() {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive) {
                delay(HEARTBEAT_INTERVAL_MS)
                val ws = webSocket
                if (ws != null && _connectionState.value.status == ConnectionStatus.CONNECTED) {
                    val ping = JsonObject().apply {
                        addProperty("type", "PING")
                        addProperty("timestamp", System.currentTimeMillis())
                    }
                    ws.send(ping.toString())
                }
            }
        }
    }

    /**
     * Attempt automatic reconnection on connection loss.
     */
    private fun attemptReconnect() {
        if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
            Log.w(TAG, "Max reconnect attempts reached")
            updateState(ConnectionStatus.DISCONNECTED, null, "Max reconnection attempts exceeded")
            return
        }

        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            reconnectAttempts++
            updateState(ConnectionStatus.RECONNECTING, currentDevice?.id)
            
            delay(RECONNECT_DELAY_MS * reconnectAttempts)
            
            currentDevice?.let { device ->
                Log.d(TAG, "Reconnect attempt $reconnectAttempts to ${device.name}")
                connect(device)
            }
        }
    }

    /**
     * Update the connection state flow.
     */
    private fun updateState(
        status: ConnectionStatus,
        deviceId: String?,
        error: String? = null
    ) {
        _connectionState.value = _connectionState.value.copy(
            deviceId = deviceId ?: _connectionState.value.deviceId,
            status = status,
            lastError = error ?: _connectionState.value.lastError,
            connectedSince = if (status == ConnectionStatus.CONNECTED) {
                _connectionState.value.connectedSince ?: System.currentTimeMillis()
            } else null,
            reconnectAttempts = if (status == ConnectionStatus.RECONNECTING) {
                reconnectAttempts
            } else 0,
            isSecure = true
        )
    }

    /**
     * Update latency measurement.
     */
    private fun updateLatency(latencyMs: Long) {
        _connectionState.value = _connectionState.value.copy(latencyMs = latencyMs)
    }

    /**
     * Check if currently connected to a TV.
     */
    fun isConnected(): Boolean {
        return _connectionState.value.status == ConnectionStatus.CONNECTED
    }

    /**
     * Get the currently connected device.
     */
    fun getCurrentDevice(): TvDevice? = currentDevice

    /**
     * Clean up all resources.
     */
    fun destroy() {
        disconnect()
        scope.cancel()
    }
}

/**
 * Generic TV message for custom protocol handling.
 */
data class TvMessage(
    val type: String,
    val payload: JsonObject
)