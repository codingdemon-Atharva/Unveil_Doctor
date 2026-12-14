package com.example.unveildoctor.di

import com.example.unveildoctor.bluetooth.session.BluetoothRepositoryImpl
import com.example.unveildoctor.data.repository.ConsultationRepositoryImpl
import com.example.unveildoctor.data.repository.DoctorRepositoryImpl
import com.example.unveildoctor.data.repository.PatientRepositoryImpl
import com.example.unveildoctor.domain.repository.BluetoothRepository
import com.example.unveildoctor.domain.repository.ConsultationRepository
import com.example.unveildoctor.domain.repository.DoctorRepository
import com.example.unveildoctor.domain.repository.PatientRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDoctorRepository(
        doctorRepositoryImpl: DoctorRepositoryImpl
    ): DoctorRepository

    @Binds
    @Singleton
    abstract fun bindPatientRepository(
        patientRepositoryImpl: PatientRepositoryImpl
    ): PatientRepository

    @Binds
    @Singleton
    abstract fun bindConsultationRepository(
        consultationRepositoryImpl: ConsultationRepositoryImpl
    ): ConsultationRepository

    @Binds
    @Singleton
    abstract fun bindBluetoothRepository(
        bluetoothRepositoryImpl: BluetoothRepositoryImpl
    ): BluetoothRepository
}
