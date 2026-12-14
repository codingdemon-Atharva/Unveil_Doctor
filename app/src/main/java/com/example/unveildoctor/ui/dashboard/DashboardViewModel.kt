package com.example.unveildoctor.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.model.Patient
import com.example.unveildoctor.domain.repository.ConsultationRepository
import com.example.unveildoctor.domain.repository.DoctorRepository
import com.example.unveildoctor.domain.repository.PatientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val doctor: Doctor? = null,
    val patients: List<Patient> = emptyList(),
    val consultations: List<ConsultationRecord> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val doctorRepository: DoctorRepository,
    private val patientRepository: PatientRepository,
    private val consultationRepository: ConsultationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                launch {
                    doctorRepository.observeCurrentDoctor().collect { doctor ->
                        _uiState.update { it.copy(doctor = doctor) }
                    }
                }
                launch {
                    patientRepository.getPatients().collect { patients ->
                        _uiState.update { it.copy(patients = patients) }
                    }
                }
                launch {
                    consultationRepository.getAllConsultations().collect { consultations ->
                        _uiState.update { it.copy(consultations = consultations) }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
