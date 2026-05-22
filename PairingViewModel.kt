package com.antigravity.os.remote.ui.screens.pairing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antigravity.os.remote.data.network.pairing.PairingManager
import com.antigravity.os.remote.data.network.pairing.PairingState
import com.antigravity.os.remote.data.network.pairing.PairingStatus
import com.antigravity.os.remote.data.repository.DeviceRepository
import com.antigravity.os.remote.domain.model.TvDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the TV pairing screen.
 *
 * Manages the pairing code entry workflow, communicates with
 * [PairingManager] for encrypted key exchange, and handles
 * pairing state transitions (INITIATING → VERIFYING → PAIRED/FAILED).
 */
@HiltViewModel
class PairingViewModel @Inject constructor(
    private val pairingManager: PairingManager,
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    val pairingState: StateFlow<PairingState> = pairingManager.pairingState

    private val _navigateToRemote = MutableStateFlow(false)
    val navigateToRemote: StateFlow<Boolean> = _navigateToRemote.asStateFlow()

    private val _selectedDevice = MutableStateFlow<TvDevice?>(null)
    val selectedDevice: StateFlow<TvDevice?> = _selectedDevice.asStateFlow()

    private var pendingPairingCode: String = ""

    fun setDevice(device: TvDevice) {
        _selectedDevice.value = device
    }

    /**
     * Called when the user enters a 6-digit pairing code.
     * Sends the code to [PairingManager] for verification.
     */
    fun onPairingCodeEntered(code: String) {
        pendingPairingCode = code
        viewModelScope.launch {
            pairingManager.confirmPairing(code)
        }
    }

    fun onCancelPairing() {
        pairingManager.cancelPairing()
    }

    fun onRetryPairing() {
        val device = _selectedDevice.value ?: return
        pairingManager.startPairing(device)
    }

    /**
     * Called when pairing succeeds. Navigates to the remote
     * dashboard after a brief confirmation interval.
     */
    fun onPairingSuccess() {
        viewModelScope.launch {
            _navigateToRemote.value = true
        }
    }

    /**
     * Observe pairing state and auto-navigate on success.
     */
    fun observePairingResult() {
        viewModelScope.launch {
            pairingManager.pairingState.collect { state ->
                if (state.status == PairingStatus.PAIRED) {
                    _navigateToRemote.value = true
                }
            }
        }
    }

    fun onNavigationConsumed() {
        _navigateToRemote.value = false
    }

    override fun onCleared() {
        super.onCleared()
        pairingManager.cancelPairing()
    }
}