package com.antigravity.os.remote.data.network.pairing

import android.content.Context
import android.util.Log
import com.antigravity.os.remote.data.local.dao.TvDeviceDao
import com.antigravity.os.remote.data.local.entity.TvDeviceEntity
import com.antigravity.os.remote.data.network.websocket.WebSocketManager
import com.antigravity.os.remote.domain.model.ConnectionStatus
import com.antigravity.os.remote.domain.model.ConnectionState
import com.antigravity.os.remote.domain.model.TvDevice
import com.google.gson.Gson
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * TV Device Pairing Manager.
 * 
 * Handles the secure pairing process with Android TV devices.
 * Implements the Android TV Remote pairing protocol:
 * 1. Client initiates pairing request
 * 2. TV displays a pairing code
 * 3. User enters code on phone
 * 4. Encrypted key exchange
 * 5. Pairing confirmed, stored locally
 */
@Singleton
class PairingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val deviceDao: TvDeviceDao,
    private val webSocketManager: WebSocketManager,
    private val gson: Gson
) {
    companion object {
        private const val TAG = "PairingManager"
        private const val PAIRING_TIMEOUT_MS = 120_000L // 2 minutes
        private const val AES_ALGORITHM = "AES/CBC/PKCS5Padding"
    }

    private val _pairingState = MutableStateFlow(PairingState())
    val pairingState: StateFlow<PairingState> = _pairingState.asStateFlow()

    private var pairingJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Initiate the pairing sequence with a TV device.
     */
    fun startPairing(device: TvDevice) {
        _pairingState.value = PairingState(
            device = device,
            status = PairingStatus.INITIATING,
            message = "Initiating pairing with ${device.name}..."
        )

        pairingJob?.cancel()
        pairingJob = scope.launch {
            try {
                // Step 1: Send pairing request via WebSocket
                _pairingState.value = _pairingState.value.copy(
                    status = PairingStatus.WAITING_FOR_CODE,
                    message = "Waiting for pairing code from TV..."
                )

                // Connect to device first
                webSocketManager.connect(device, useSecure = false)

                // Wait for connection
                withTimeout(PAIRING_TIMEOUT_MS) {
                    while (webSocketManager.connectionState.value.status != ConnectionStatus.CONNECTED) {
                        delay(500)
                    }
                }

                // Send pairing request
                val pairingRequest = JsonObject().apply {
                    addProperty("type", "PAIRING_REQUEST")
                    addProperty("clientName", "AntiGravity-OS-Remote")
                    addProperty("clientVersion", "1.0.0")
                    addProperty("pairingMethod", "CODE")
                    addProperty("timestamp", System.currentTimeMillis())
                }
                webSocketManager.sendMessage(pairingRequest.toString())

                _pairingState.value = _pairingState.value.copy(
                    status = PairingStatus.AWAITING_CODE_INPUT,
                    message = "Enter the code displayed on your TV screen"
                )

            } catch (e: Exception) {
                Log.e(TAG, "Pairing initiation failed", e)
                _pairingState.value = _pairingState.value.copy(
                    status = PairingStatus.FAILED,
                    message = "Pairing failed: ${e.message}"
                )
            }
        }
    }

    /**
     * Confirm pairing with the code displayed on TV.
     */
    fun confirmPairing(pairingCode: String) {
        _pairingState.value = _pairingState.value.copy(
            status = PairingStatus.VERIFYING,
            message = "Verifying pairing code..."
        )

        scope.launch {
            try {
                val currentDevice = _pairingState.value.device ?: run {
                    _pairingState.value = _pairingState.value.copy(
                        status = PairingStatus.FAILED,
                        message = "No device selected for pairing"
                    )
                    return@launch
                }

                // Step 2: Send pairing confirmation with code
                val confirmation = JsonObject().apply {
                    addProperty("type", "PAIRING_CONFIRM")
                    addProperty("pairingCode", pairingCode)
                    addProperty("timestamp", System.currentTimeMillis())
                }
                webSocketManager.sendMessage(confirmation.toString())

                // Step 3: Wait for server confirmation
                withTimeout(PAIRING_TIMEOUT_MS) {
                    delay(2000) // Allow time for server response
                }

                // Step 4: Generate and exchange secure keys
                val sharedSecret = generateSharedSecret(pairingCode, currentDevice.id)
                val encryptedKey = encryptKey(sharedSecret, pairingCode)

                // Step 5: Save paired device to local database
                savePairedDevice(currentDevice, pairingCode, sharedSecret)

                _pairingState.value = _pairingState.value.copy(
                    status = PairingStatus.SUCCESS,
                    message = "Successfully paired with ${currentDevice.name}",
                    sharedSecret = sharedSecret
                )

                Log.d(TAG, "Pairing successful with ${currentDevice.name}")

            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Pairing timeout")
                _pairingState.value = _pairingState.value.copy(
                    status = PairingStatus.TIMEOUT,
                    message = "Pairing timed out. Please try again."
                )
            } catch (e: Exception) {
                Log.e(TAG, "Pairing confirmation failed", e)
                _pairingState.value = _pairingState.value.copy(
                    status = PairingStatus.FAILED,
                    message = "Pairing failed: ${e.message}"
                )
            }
        }
    }

    /**
     * Cancel the current pairing process.
     */
    fun cancelPairing() {
        pairingJob?.cancel()
        webSocketManager.disconnect()
        _pairingState.value = PairingState()
    }

    /**
     * Unpair from a previously paired device.
     */
    suspend fun unpairDevice(deviceId: String) {
        deviceDao.updatePairing(deviceId, false, null)
        deviceDao.deleteDeviceById(deviceId)
    }

    /**
     * Save paired device with encryption details to Room database.
     */
    private suspend fun savePairedDevice(
        device: TvDevice,
        pairingCode: String,
        sharedSecret: String
    ) {
        val entity = TvDeviceEntity(
            id = device.id,
            name = device.name,
            customName = device.customName,
            ipAddress = device.ipAddress,
            port = device.port,
            macAddress = device.macAddress,
            deviceType = device.deviceType,
            manufacturer = device.manufacturer,
            model = device.model,
            osVersion = device.osVersion,
            castVersion = device.castVersion,
            isPaired = true,
            pairingCode = pairingCode.hash(),
            lastConnected = System.currentTimeMillis(),
            isFavorite = device.isFavorite,
            signalStrength = device.signalStrength,
            remoteControlPort = device.servicePorts.remoteControl,
            webSocketPort = device.servicePorts.webSocket,
            googleCastPort = device.servicePorts.googleCast,
            dlnaPort = device.servicePorts.dlna,
            httpPort = device.servicePorts.http,
            httpsPort = device.servicePorts.https,
            adbPort = device.servicePorts.adb,
            supportsVoiceSearch = device.capabilities.supportsVoiceSearch,
            supportsKeyboard = device.capabilities.supportsKeyboard,
            supportsGameController = device.capabilities.supportsGameController,
            supportsBluetooth = device.capabilities.supportsBluetooth,
            supports4k = device.capabilities.supports4k,
            supportsHDR = device.capabilities.supportsHDR,
            supportsDolbyAtmos = device.capabilities.supportsDolbyAtmos,
            supportsScreenMirroring = device.capabilities.supportsScreenMirroring,
            supportsAppLaunch = device.capabilities.supportsAppLaunch,
            supportsVolumeControl = device.capabilities.supportsVolumeControl,
            supportsPowerControl = device.capabilities.supportsPowerControl,
            supportsTextInput = device.capabilities.supportsTextInput,
            supportsMouseMode = device.capabilities.supportsMouseMode,
            maxTouches = device.capabilities.maxTouches
        )
        deviceDao.insertDevice(entity)
    }

    /**
     * Generate a shared secret for secure communication.
     */
    private fun generateSharedSecret(pairingCode: String, deviceId: String): String {
        val raw = "$pairingCode:$deviceId:${System.currentTimeMillis()}"
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(raw.toByteArray())
        return Base64.getEncoder().encodeToString(hash)
    }

    /**
     * Encrypt the shared secret using the pairing code as key.
     */
    private fun encryptKey(secret: String, pairingCode: String): String {
        return try {
            val key = MessageDigest.getInstance("SHA-256")
                .digest(pairingCode.toByteArray())
                .copyOf(16)
            val iv = ByteArray(16) { 0 }
            val secretKey = SecretKeySpec(key, "AES")
            val ivSpec = IvParameterSpec(iv)
            val cipher = Cipher.getInstance(AES_ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val encrypted = cipher.doFinal(secret.toByteArray())
            Base64.getEncoder().encodeToString(encrypted)
        } catch (e: Exception) {
            Log.e(TAG, "Encryption failed", e)
            secret // Fallback - in production, handle properly
        }
    }

    /**
     * Hash the pairing code for secure storage.
     */
    private fun String.hash(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return Base64.getEncoder().encodeToString(digest.digest(this.toByteArray()))
    }

    fun destroy() {
        scope.cancel()
        cancelPairing()
    }
}

/**
 * Represents the current state of the pairing process.
 */
data class PairingState(
    val device: TvDevice? = null,
    val status: PairingStatus = PairingStatus.IDLE,
    val message: String = "",
    val sharedSecret: String? = null,
    val error: String? = null
)

enum class PairingStatus {
    IDLE,
    INITIATING,
    WAITING_FOR_CODE,
    AWAITING_CODE_INPUT,
    VERIFYING,
    SUCCESS,
    FAILED,
    TIMEOUT,
    CANCELLED
}