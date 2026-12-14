package com.example.unveildoctor.domain.repository

import com.example.unveildoctor.domain.model.Patient
import kotlinx.coroutines.flow.Flow

interface PatientRepository {
    fun getPatients(): Flow<List<Patient>>
    suspend fun getPatientById(id: String): Patient?
    suspend fun insertPatient(patient: Patient)
    suspend fun deletePatient(id: String)
}
