package com.example.unveildoctor.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.data.local.EphemeralSessionVault
import com.example.unveildoctor.domain.model.PatientTransferData
import com.example.unveildoctor.domain.model.TransferProgress
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.domain.repository.BluetoothRepository
import com.example.unveildoctor.domain.repository.DoctorRepository
import com.unveil.core.protocol.DoctorTakeHomePlanV2
import com.unveil.core.protocol.MaskedBriefingV2
import com.unveil.core.protocol.WipeReceiptV2
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientTransferViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository,
    private val ephemeralSessionVault: EphemeralSessionVault,
    private val doctorRepository: DoctorRepository
) : ViewModel() {

    val connectionState: StateFlow<BluetoothConnectionState> = bluetoothRepository.connectionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BluetoothConnectionState.Disconnected)

    val transferProgress: StateFlow<TransferProgress> = bluetoothRepository.transferProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransferProgress(0, 100, 0f, "Idle"))

    val transferredData: StateFlow<PatientTransferData?> = bluetoothRepository.transferredData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeBriefing: StateFlow<MaskedBriefingV2?> = ephemeralSessionVault.activeBriefing
    val remainingSeconds: StateFlow<Long> = ephemeralSessionVault.remainingSeconds
    val lastWipeReceipt: StateFlow<WipeReceiptV2?> = ephemeralSessionVault.lastWipeReceipt

    private val _carePlanStatus = MutableStateFlow<String?>(null)
    val carePlanStatus: StateFlow<String?> = _carePlanStatus.asStateFlow()

    fun pushTakeHomePlan(
        biologicalExplanation: String,
        recommendedFollowUp: String,
        counselingReferralNote: String,
        reassuranceNote: String
    ) {
        viewModelScope.launch {
            val doc = doctorRepository.getCurrentDoctor()
            val sessionId = activeBriefing.value?.sessionId ?: transferredData.value?.sessionRef ?: "UNV-LOCAL"
            val plan = DoctorTakeHomePlanV2(
                sessionId = sessionId,
                doctorDisplayName = doc?.fullName?.takeIf { it.isNotBlank() }?.let { "Dr. $it" }
                    ?: "Attending Clinician",
                clinicName = doc?.clinicName?.takeIf { it.isNotBlank() } ?: "Unveil Partner Clinic",
                biologicalExplanation = biologicalExplanation.trim(),
                recommendedFollowUp = recommendedFollowUp.trim(),
                counselingReferralNote = counselingReferralNote.trim(),
                reassuranceNote = reassuranceNote.trim(),
                issuedAtMillis = System.currentTimeMillis()
            )
            bluetoothRepository.sendTakeHomePlan(plan)
                .onSuccess {
                    _carePlanStatus.value = "Take-home care plan encrypted & pushed to patient's phone."
                }
                .onFailure { err ->
                    _carePlanStatus.value = "Prepared locally (${err.message ?: "BLE disconnected"})."
                }
        }
    }

    fun wipeEphemeralSession(reason: String = EphemeralSessionVault.TRIGGER_MANUAL): WipeReceiptV2? {
        val receipt = ephemeralSessionVault.wipeNow(reason)
        viewModelScope.launch {
            if (receipt != null) {
                bluetoothRepository.notifyEphemeralWipeReceipt(receipt)
            }
            bluetoothRepository.cancelTransfer()
            bluetoothRepository.disconnect()
        }
        return receipt
    }

    fun cancelTransfer() {
        wipeEphemeralSession(EphemeralSessionVault.TRIGGER_MANUAL)
    }
}
