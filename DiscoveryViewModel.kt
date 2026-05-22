package com.antigravity.os.remote.ui.screens.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.network.discovery.DeviceDiscoveryManager
import com.antigravity.os.remote.data.network.pairing.PairingManager
import com.antigravity.os.remote.data.repository.DeviceRepository
import com.antigravity.os.remote.domain.model.TvDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the TV device discovery screen.
 *
 * Manages mDNS/NSD network scanning and previously paired
 * device listing. Exposes combined discovered + saved device
 * flows for the UI.
 */
@HiltViewModel
class DiscoveryViewModel @Inject constructor(
    private val discoveryManager: DeviceDiscoveryManager,
    private val deviceRepository: DeviceRepository,
    private val pairingManager: PairingManager
) : ViewModel() {

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _navigateToPairing = MutableStateFlow<TvDevice?>(null)
    val navigateToPairing: StateFlow<TvDevice?> = _navigateToPairing.asStateFlow()

    /**
     * Combined list: discovered LAN devices + previously paired devices from Room.
     * Deduplication is handled by matching IP/MAC addresses.
     */
    val devices: StateFlow<List<TvDevice>> = combine(
        discoveryManager.discoveredDevices,
        deviceRepository.getPairedDevices()
            .catch { emit(emptyList()) }
    ) { discovered, paired ->
        val pairedIps = paired.map { it.ipAddress }.toSet()
        val newDiscovered = discovered.filter { it.ipAddress !in pairedIps }
        paired + newDiscovered
    }.stateIn(
        scope = viewModelScope,
        started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        loadSavedDevices()
        startDiscovery()
    }

    private fun loadSavedDevices() {
        viewModelScope.launch {
            // Pre-loaded via combine above; ensures Room data is warm
        }
    }

    fun startDiscovery() {
        discoveryManager.startDiscovery()
        viewModelScope.launch {
            discoveryManager.isScanning.collect { scanning ->
                _isScanning.value = scanning
            }
        }
    }

    fun stopDiscovery() {
        viewModelScope.launch {
            discoveryManager.stopDiscovery()
            _isScanning.value = false
        }
    }

    fun onScan() {
        startDiscovery()
    }

    fun onDeviceSelected(device: TvDevice) {
        // If device was already paired, connect directly;
        // otherwise, initiate pairing flow.
        if (device.isPaired) {
            _navigateToPairing.value = device
        } else {
            // Begin pairing process with discovered device
            pairingManager.startPairing(device)
            _navigateToPairing.value = device
        }
    }

    fun onNavigationConsumed() {
        _navigateToPairing.value = null
    }

    override fun onCleared() {
        super.onCleared()
        discoveryManager.stopDiscovery()
    }
}