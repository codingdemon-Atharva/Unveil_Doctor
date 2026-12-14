package com.example.unveildoctor.domain.repository

import com.example.unveildoctor.domain.model.ConsultationRecord
import kotlinx.coroutines.flow.Flow

interface ConsultationRepository {
    fun getConsultationsForPatient(patientId: String): Flow<List<ConsultationRecord>>
    fun getAllConsultations(): Flow<List<ConsultationRecord>>
    suspend fun saveConsultation(record: ConsultationRecord)
}
