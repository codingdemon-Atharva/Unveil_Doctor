package com.example.unveildoctor.ui.patients

import androidx.lifecycle.ViewModel
import com.example.unveildoctor.domain.model.Patient
import com.example.unveildoctor.domain.repository.PatientRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class PatientsViewModel @Inject constructor(
    private val patientRepository: PatientRepository
) : ViewModel() {
    val patients: Flow<List<Patient>> = patientRepository.getPatients()
}
