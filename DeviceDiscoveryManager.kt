package com.antigravity.os.remote.data.network.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import com.antigravity.os.remote.domain.model.DeviceCapabilities
import com.antigravity.os.remote.domain.model.DeviceType
import com.antigravity.os.remote.domain.model.ServicePorts
import com.antigravity.os.remote.domain.model.TvDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * mDNS / NSD (Network Service Discovery) Manager.
 * 
 * Discovers Android TV devices on the local WiFi network using
 * Android's built-in NSD (Network Service Discovery) API.
 * 
 * Service types discovered:
 * - _androidtvremote._tcp  -> Android TV Remote Service
 * - _googlecast._tcp       -> Google Cast / Chromecast
 * - _amzn-alexa._tcp       -> Amazon Fire TV
 * - _roku-rcp._tcp         -> Roku devices
 */
@Singleton
class DeviceDiscoveryManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val nsdManager: NsdManager? by lazy {
        context.getSystemService(Context.NSD_SERVICE) as? NsdManager
    }
    
    private val wifiManager: WifiManager by lazy {
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    }

    private val _discoveredDevices = MutableStateFlow<List<TvDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<TvDevice>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanError = MutableStateFlow<String?>(null)
    val scanError: StateFlow<String?> = _scanError.asStateFlow()

    private val discoveredDevicesMap = ConcurrentHashMap<String, TvDevice>()
    private var discoveryListeners = mutableListOf<NsdManager.DiscoveryListener>()
    private var resolveListeners = mutableListOf<NsdManager.ResolveListener>()

    private val serviceTypes = listOf(
        "_androidtvremote._tcp",
        "_googlecast._tcp",
        "_amzn-alexa._tcp",
        "_roku-rcp._tcp",
        "_lg-webos._tcp",
        "_samsung-tv._tcp"
    )

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    /**
     * Start network discovery for all supported TV service types.
     */
    fun startDiscovery(timeoutMs: Long = 10_000L) {
        if (_isScanning.value) return
        
        _isScanning.value = true
        _scanError.value = null
        discoveredDevicesMap.clear()
        _discoveredDevices.value = emptyList()

        if (!isWifiConnected()) {
            _scanError.value = "WiFi not connected. Please connect to a WiFi network."
            _isScanning.value = false
            return
        }

        // Discover each service type
        serviceTypes.forEach { serviceType ->
            startServiceDiscovery(serviceType)
        }

        // Auto-stop after timeout
        scope.launch {
            delay(timeoutMs)
            stopDiscovery()
        }
    }

    /**
     * Stop all active discovery listeners.
     */
    fun stopDiscovery() {
        if (!_isScanning.value) return

        discoveryListeners.forEach { listener ->
            try {
                nsdManager?.stopServiceDiscovery(listener)
            } catch (e: Exception) {
                Timber.e(e, "Error stopping discovery listener")
            }
        }
        discoveryListeners.clear()
        resolveListeners.clear()
        _isScanning.value = false
        
        // Update the flow with final discovered devices
        _discoveredDevices.value = discoveredDevicesMap.values.toList()
    }

    /**
     * Discover a specific service type on the network.
     */
    private fun startServiceDiscovery(serviceType: String) {
        val discoveryListener = object : NsdManager.DiscoveryListener {
            
            override fun onDiscoveryStarted(serviceType: String) {
                Timber.d("Discovery started: $serviceType")
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                Timber.d("Service found: ${service.serviceName} - ${service.serviceType}")
                
                // Resolve the service to get IP and port details
                val resolveListener = object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                        Timber.w("Resolve failed: ${serviceInfo.serviceName}, error: $errorCode")
                        
                        // Add device with partial info even if resolve fails
                        val device = createDeviceFromServiceInfo(serviceInfo, serviceType)
                        discoveredDevicesMap[device.id] = device
                        _discoveredDevices.value = discoveredDevicesMap.values.toList()
                    }

                    override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                        Timber.d("Service resolved: ${serviceInfo.serviceName} -> ${serviceInfo.host}:${serviceInfo.port}")
                        
                        val device = createDeviceFromServiceInfo(serviceInfo, serviceType)
                        discoveredDevicesMap[device.id] = device
                        _discoveredDevices.value = discoveredDevicesMap.values.toList()
                    }
                }
                resolveListeners.add(resolveListener)
                nsdManager?.resolveService(service, resolveListener)
            }

            override fun onServiceLost(service: NsdServiceInfo) {
                Timber.d("Service lost: ${service.serviceName}")
                
                // Remove lost device
                discoveredDevicesMap.entries.removeAll { entry ->
                    entry.value.name == service.serviceName
                }
                _discoveredDevices.value = discoveredDevicesMap.values.toList()
            }

            override fun onDiscoveryStopped(serviceType: String) {
                Timber.d("Discovery stopped: $serviceType")
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                Timber.e("Start discovery failed: $serviceType, error: $errorCode")
                _scanError.value = "Discovery failed for $serviceType (error: $errorCode)"
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
                Timber.e("Stop discovery failed: $serviceType, error: $errorCode")
            }
        }

        discoveryListeners.add(discoveryListener)
        nsdManager?.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
    }

    /**
     * Create a TvDevice model from resolved NsdServiceInfo.
     */
    private fun createDeviceFromServiceInfo(
        serviceInfo: NsdServiceInfo,
        serviceType: String
    ): TvDevice {
        val deviceType = DeviceType.fromServiceType(serviceType)
        val host = serviceInfo.host
        val port = serviceInfo.port
        
        return TvDevice(
            id = generateDeviceId(serviceInfo),
            name = serviceInfo.serviceName,
            ipAddress = host?.hostAddress ?: "0.0.0.0",
            port = if (port > 0) port else getDefaultPort(deviceType),
            deviceType = deviceType,
            manufacturer = extractManufacturer(serviceInfo),
            model = extractModel(serviceInfo),
            signalStrength = getSignalStrength(),
            servicePorts = ServicePorts(
                remoteControl = port,
                webSocket = port,
                googleCast = if (deviceType == DeviceType.CHROMECAST) port else 8008
            ),
            capabilities = getDefaultCapabilities(deviceType)
        )
    }

    /**
     * Generate a stable device ID from service info.
     */
    private fun generateDeviceId(serviceInfo: NsdServiceInfo): String {
        val raw = "${serviceInfo.serviceName}_${serviceInfo.host?.hostAddress}_${serviceInfo.port}"
        return raw.hashCode().toString()
    }

    /**
     * Extract manufacturer from service attributes.
     */
    private fun extractManufacturer(serviceInfo: NsdServiceInfo): String {
        val attrs = mutableMapOf<String, ByteArray>()
        serviceInfo.attributes?.let { map -> attrs.putAll(map) }
        
        return attrs["manufacturer"]?.let { String(it) }
            ?: attrs["mf"]?.let { String(it) }
            ?: "Unknown"
    }

    /**
     * Extract model from service attributes.
     */
    private fun extractModel(serviceInfo: NsdServiceInfo): String {
        val attrs = mutableMapOf<String, ByteArray>()
        serviceInfo.attributes?.let { map -> attrs.putAll(map) }
        
        return attrs["model"]?.let { String(it) }
            ?: attrs["md"]?.let { String(it) }
            ?: "Unknown"
    }

    /**
     * Get default port based on device type.
     */
    private fun getDefaultPort(deviceType: DeviceType): Int = when (deviceType) {
        DeviceType.CHROMECAST -> 8008
        DeviceType.ANDROID_TV, DeviceType.GOOGLE_TV, DeviceType.NVIDIA_SHIELD -> 6466
        DeviceType.AMAZON_FIRE_TV -> 8008
        DeviceType.ROKU -> 8060
        DeviceType.LG_WEBOS -> 3000
        DeviceType.SAMSUNG_TIZEN -> 8001
        DeviceType.UNKNOWN -> 6466
    }

    /**
     * Get default capabilities for a device type.
     */
    private fun getDefaultCapabilities(deviceType: DeviceType): DeviceCapabilities {
        return when (deviceType) {
            DeviceType.CHROMECAST -> DeviceCapabilities(
                supportsVoiceSearch = false,
                supportsKeyboard = false,
                supports4k = true,
                supportsVolumeControl = true
            )
            DeviceType.NVIDIA_SHIELD -> DeviceCapabilities(
                supportsGameController = true,
                supports4k = true,
                supportsHDR = true,
                supportsDolbyAtmos = true
            )
            DeviceType.ROKU -> DeviceCapabilities(
                supportsVoiceSearch = true,
                supportsAppLaunch = true
            )
            else -> DeviceCapabilities()
        }
    }

    /**
     * Check if device is connected to WiFi.
     */
    private fun isWifiConnected(): Boolean {
        return try {
            val wifiInfo = wifiManager.connectionInfo
            wifiInfo != null && wifiInfo.ipAddress != 0
        } catch (e: Exception) {
            Timber.e(e, "Error checking WiFi status")
            false
        }
    }

    /**
     * Get current WiFi signal strength (0-100).
     */
    private fun getSignalStrength(): Int {
        return try {
            val wifiInfo = wifiManager.connectionInfo
            val rssi = wifiInfo.rssi
            // Convert RSSI to percentage (0-100)
            when {
                rssi >= -50 -> 100
                rssi >= -60 -> 80
                rssi >= -70 -> 60
                rssi >= -80 -> 40
                rssi >= -90 -> 20
                else -> 10
            }
        } catch (e: Exception) {
            0
        }
    }

    /**
     * Get the device's own IP address on the WiFi network.
     */
    fun getLocalIpAddress(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                if (networkInterface.isLoopback || !networkInterface.isUp) continue
                
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is java.net.Inet4Address) {
                        return address.hostAddress
                    }
                }
            }
            null
        } catch (e: Exception) {
            Timber.e(e, "Error getting local IP")
            null
        }
    }

    /**
     * Scan a specific IP range for TV devices (fallback method).
     */
    fun scanIpRange(baseIp: String, startRange: Int = 1, endRange: Int = 254) {
        scope.launch {
            _isScanning.value = true
            
            val prefix = baseIp.substringBeforeLast(".")
            
            (startRange..endRange).forEach { i ->
                val ip = "$prefix.$i"
                probeDevice(ip)
            }
            
            delay(5000)
            _isScanning.value = false
            _discoveredDevices.value = discoveredDevicesMap.values.toList()
        }
    }

    /**
     * Probe a specific IP for TV services via HTTP.
     */
    private suspend fun probeDevice(ip: String) {
        try {
            val url = java.net.URL("http://$ip:8008/ssdp/device-desc.xml")
            val connection = withContext(Dispatchers.IO) {
                url.openConnection() as java.net.HttpURLConnection
            }
            connection.connectTimeout = 2000
            connection.readTimeout = 2000
            connection.requestMethod = "GET"
            
            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val body = connection.inputStream.bufferedReader().readText()
                val name = extractXmlValue(body, "friendlyName") ?: extractXmlValue(body, "name") ?: "Unknown TV"
                
                val device = TvDevice(
                    id = ip.hashCode().toString(),
                    name = name,
                    ipAddress = ip,
                    port = 8008,
                    deviceType = DeviceType.CHROMECAST,
                    signalStrength = getSignalStrength()
                )
                discoveredDevicesMap[device.id] = device
                _discoveredDevices.value = discoveredDevicesMap.values.toList()
            }
            connection.disconnect()
        } catch (e: Exception) {
            // Device not found at this IP, skip
        }
    }

    /**
     * Simple XML value extractor for SSDP responses.
     */
    private fun extractXmlValue(xml: String, tagName: String): String? {
        val regex = Regex("<$tagName[^>]*>(.*?)</$tagName>", RegexOption.IGNORE_CASE)
        return regex.find(xml)?.groupValues?.get(1)?.trim()
    }

    fun destroy() {
        stopDiscovery()
        scope.cancel()
    }
}