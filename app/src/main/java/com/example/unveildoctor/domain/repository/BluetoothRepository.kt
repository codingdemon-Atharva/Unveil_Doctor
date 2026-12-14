package com.example.unveildoctor.domain.repository

import com.example.unveildoctor.domain.model.DiscoveredDevice
import com.example.unveildoctor.domain.model.PatientTransferData
import com.example.unveildoctor.domain.model.TransferProgress
import com.example.unveildoctor.domain.model.VitalSigns
import kotlinx.coroutines.flow.Flow

sealed interface BluetoothConnectionState {
    object Disconnected : BluetoothConnectionState
    object Scanning : BluetoothConnectionState
    object ScanCompleted : BluetoothConnectionState
    object Connecting : BluetoothConnectionState
    object DiscoveringServices : BluetoothConnectionState
    object Connected : BluetoothConnectionState
    object Authenticating : BluetoothConnectionState
    object Authenticated : BluetoothConnectionState
    object ConsentRequested : BluetoothConnectionState
    object ConsentApproved : BluetoothConnectionState
    object ConsentRejected : BluetoothConnectionState
    object Transferring : BluetoothConnectionState
    object TransferComplete : BluetoothConnectionState
    data class Error(val message: String) : BluetoothConnectionState
}

interface BluetoothRepository {
    val connectionState: Flow<BluetoothConnectionState>
    val discoveredDevices: Flow<List<DiscoveredDevice>>
    val transferProgress: Flow<TransferProgress>
    val transferredData: Flow<PatientTransferData?>
    val vitalSignsStream: Flow<VitalSigns>

    fun startScanning()
    fun stopScanning()
    suspend fun connect(deviceAddress: String)
    suspend fun authenticate(doctorId: String)
    suspend fun requestConsent(categories: List<String>)
    suspend fun startDataTransfer()
    suspend fun cancelTransfer()
    suspend fun disconnect()
}
