package com.example.unveildoctor.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.DiscoveredDevice
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.domain.repository.BluetoothRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientDiscoveryViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository
) : ViewModel() {

    val connectionState: StateFlow<BluetoothConnectionState> = bluetoothRepository.connectionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BluetoothConnectionState.Disconnected)

    val discoveredDevices: StateFlow<List<DiscoveredDevice>> = bluetoothRepository.discoveredDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun startScanning() {
        bluetoothRepository.startScanning()
    }

    fun stopScanning() {
        bluetoothRepository.stopScanning()
    }

    fun selectDevice(device: DiscoveredDevice, onConnected: () -> Unit) {
        if (!device.isUnveilPatient) return
        viewModelScope.launch {
            bluetoothRepository.stopScanning()
            bluetoothRepository.connect(device.address)
            bluetoothRepository.authenticate("Dr. House")
            onConnected()
        }
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothRepository.stopScanning()
    }
}
