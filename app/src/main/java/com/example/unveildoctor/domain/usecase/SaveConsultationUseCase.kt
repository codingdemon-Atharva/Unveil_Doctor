package com.example.unveildoctor.domain.usecase

import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.domain.repository.ConsultationRepository

class SaveConsultationUseCase(private val consultationRepository: ConsultationRepository) {
    suspend operator fun invoke(record: ConsultationRecord) {
        consultationRepository.saveConsultation(record)
    }
}
