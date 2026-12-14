package com.example.unveildoctor.domain.usecase

import com.example.unveildoctor.domain.model.Patient
import com.example.unveildoctor.domain.repository.PatientRepository
import kotlinx.coroutines.flow.Flow

class GetPatientsUseCase(private val patientRepository: PatientRepository) {
    operator fun invoke(): Flow<List<Patient>> {
        return patientRepository.getPatients()
    }
}
