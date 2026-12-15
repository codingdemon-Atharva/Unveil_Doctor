package com.example.unveildoctor.ui.consultation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.domain.model.VitalSigns
import com.example.unveildoctor.domain.repository.BluetoothRepository
import com.example.unveildoctor.domain.repository.ConsultationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConsultationViewModel @Inject constructor(
    bluetoothRepository: BluetoothRepository,
    private val consultationRepository: ConsultationRepository
) : ViewModel() {
    val vitalSignsStream: Flow<VitalSigns> = bluetoothRepository.vitalSignsStream

    fun saveConsultation(record: ConsultationRecord, onSaved: () -> Unit) {
        viewModelScope.launch {
            consultationRepository.saveConsultation(record)
            onSaved()
        }
    }
}
