package com.example.unveildoctor.domain.repository

import com.example.unveildoctor.domain.model.Doctor
import kotlinx.coroutines.flow.Flow

interface DoctorRepository {
    suspend fun registerDoctor(doctor: Doctor, password: String): Result<Unit>
    suspend fun loginDoctor(email: String, password: String): Result<Doctor>
    suspend fun getCurrentDoctor(): Doctor?
    fun observeCurrentDoctor(): Flow<Doctor?>
    suspend fun updateProfile(doctor: Doctor): Result<Unit>
    suspend fun logout()
}
