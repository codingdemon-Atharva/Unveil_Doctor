package com.example.unveildoctor.data.repository

import com.example.unveildoctor.domain.model.Patient
import com.example.unveildoctor.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientRepositoryImpl @Inject constructor() : PatientRepository {
    private val _patients = MutableStateFlow<List<Patient>>(emptyList())

    override fun getPatients(): Flow<List<Patient>> = _patients

    override suspend fun getPatientById(id: String): Patient? {
        return _patients.value.find { it.id == id }
    }

    override suspend fun insertPatient(patient: Patient) {
        _patients.update { current ->
            if (current.any { it.id == patient.id }) {
                current.map { if (it.id == patient.id) patient else it }
            } else {
                current + patient
            }
        }
    }

    override suspend fun deletePatient(id: String) {
        _patients.update { current -> current.filter { it.id != id } }
    }
}
