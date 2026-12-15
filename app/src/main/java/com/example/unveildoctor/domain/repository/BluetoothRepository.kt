package com.example.unveildoctor.domain.repository

import com.example.unveildoctor.domain.model.DiscoveredDevice
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.model.PatientTransferData
import com.example.unveildoctor.domain.model.TransferProgress
import com.example.unveildoctor.domain.model.VitalSigns
import com.unveil.core.protocol.ClinicQrPayloadV2
import com.unveil.core.protocol.DoctorTakeHomePlanV2
import com.unveil.core.protocol.WipeReceiptV2
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface BluetoothConnectionState {
    object Idle : BluetoothConnectionState
    object CheckingPermissions : BluetoothConnectionState
    object CheckingHardware : BluetoothConnectionState
    object Disconnected : BluetoothConnectionState
    object Scanning : BluetoothConnectionState
    object DeviceFound : BluetoothConnectionState
    object ScanCompleted : BluetoothConnectionState
    object Stopping : BluetoothConnectionState
    object Connecting : BluetoothConnectionState
    object DiscoveringServices : BluetoothConnectionState
    object Connected : BluetoothConnectionState
    object Authenticating : BluetoothConnectionState
    object Authenticated : BluetoothConnectionState
    object RequestSent : BluetoothConnectionState
    object WaitingForPatient : BluetoothConnectionState
    object ConsentApproved : BluetoothConnectionState
    object ConsentPartiallyApproved : BluetoothConnectionState
    object ConsentRejected : BluetoothConnectionState
    object TransferPending : BluetoothConnectionState
    object Transferring : BluetoothConnectionState
    object TransferCompleted : BluetoothConnectionState
    data class TransferFailed(val reason: String) : BluetoothConnectionState
    data class Error(val message: String) : BluetoothConnectionState
}

interface BluetoothRepository {
    val connectionState: Flow<BluetoothConnectionState>
    val discoveredDevices: Flow<List<DiscoveredDevice>>
    val transferProgress: Flow<TransferProgress>
    val transferredData: Flow<PatientTransferData?>
    val vitalSignsStream: Flow<VitalSigns>
    val activeClinicQr: StateFlow<ClinicQrPayloadV2?>
    val activeTrustMatchCode: StateFlow<String?>

    fun prepareClinicQrSession(doctor: Doctor?): ClinicQrPayloadV2
    fun startScanning()
    fun stopScanning()
    suspend fun connect(deviceAddress: String)
    suspend fun sendTakeHomePlan(plan: DoctorTakeHomePlanV2): Result<Unit>
    suspend fun notifyEphemeralWipeReceipt(receipt: WipeReceiptV2)
    suspend fun cancelTransfer()
    suspend fun disconnect()
}
