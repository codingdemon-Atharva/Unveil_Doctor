package com.example.unveildoctor.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.domain.repository.BluetoothRepository
import com.example.unveildoctor.domain.repository.DoctorRepository
import com.unveil.core.protocol.ClinicQrPayloadV2
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientDiscoveryViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository,
    private val doctorRepository: DoctorRepository
) : ViewModel() {

    val connectionState: StateFlow<BluetoothConnectionState> = bluetoothRepository.connectionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BluetoothConnectionState.Disconnected)

    val activeClinicQr: StateFlow<ClinicQrPayloadV2?> = bluetoothRepository.activeClinicQr
    val activeTrustMatchCode: StateFlow<String?> = bluetoothRepository.activeTrustMatchCode

    val currentDoctor: StateFlow<Doctor?> = doctorRepository.observeCurrentDoctor()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun refreshClinicQrSession() {
        viewModelScope.launch {
            val doc = doctorRepository.getCurrentDoctor()
            bluetoothRepository.prepareClinicQrSession(doc)
        }
    }

    fun startPassiveListening() {
        refreshClinicQrSession()
        bluetoothRepository.startScanning()
    }

    fun stopPassiveListening() {
        bluetoothRepository.stopScanning()
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothRepository.stopScanning()
    }
}
