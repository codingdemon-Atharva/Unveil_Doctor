package com.example.unveildoctor.data.repository

import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.domain.repository.ConsultationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConsultationRepositoryImpl @Inject constructor() : ConsultationRepository {
    private val _consultations = MutableStateFlow<List<ConsultationRecord>>(emptyList())

    override fun getConsultationsForPatient(patientId: String): Flow<List<ConsultationRecord>> {
        return _consultations.map { list -> list.filter { it.patientId == patientId } }
    }

    override fun getAllConsultations(): Flow<List<ConsultationRecord>> {
        return _consultations
    }

    override suspend fun saveConsultation(record: ConsultationRecord) {
        _consultations.value = _consultations.value + record
    }
}
