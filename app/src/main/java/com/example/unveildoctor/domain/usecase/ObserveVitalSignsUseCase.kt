package com.example.unveildoctor.domain.usecase

import com.example.unveildoctor.domain.model.VitalSigns
import com.example.unveildoctor.domain.repository.BluetoothRepository
import kotlinx.coroutines.flow.Flow

class ObserveVitalSignsUseCase(private val bluetoothRepository: BluetoothRepository) {
    operator fun invoke(): Flow<VitalSigns> {
        return bluetoothRepository.vitalSignsStream
    }
}
