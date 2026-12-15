package com.example.unveildoctor.data.repository

import com.example.unveildoctor.data.local.dao.DoctorDao
import com.example.unveildoctor.data.local.entity.DoctorEntity
import com.example.unveildoctor.data.security.SecurityManager
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.repository.DoctorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DoctorRepositoryImpl @Inject constructor(
    private val doctorDao: DoctorDao,
    private val securityManager: SecurityManager
) : DoctorRepository {

    override suspend fun registerDoctor(doctor: Doctor, password: String): Result<Unit> {
        return try {
            val existing = doctorDao.getDoctorByEmail(doctor.email)
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Email already registered"))
            }
            val passwordHash = securityManager.hashPassword(password)
            val entity = DoctorEntity(
                fullName = doctor.fullName,
                email = doctor.email,
                mobileNumber = doctor.mobileNumber,
                passwordHash = passwordHash,
                medicalRegistrationNumber = doctor.medicalRegistrationNumber,
                qualification = doctor.qualification,
                specialisation = doctor.specialisation,
                yearsOfExperience = doctor.yearsOfExperience,
                clinicName = doctor.clinicName,
                clinicAddress = doctor.clinicAddress,
                city = doctor.city,
                state = doctor.state,
                consultationType = doctor.consultationType,
                verificationStatus = "PENDING"
            )
            doctorDao.insertDoctor(entity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginDoctor(email: String, password: String): Result<Doctor> {
        return try {
            val entity = doctorDao.getDoctorByEmail(email)
                ?: return Result.failure(IllegalArgumentException("Doctor not found with this email"))
            if (!securityManager.verifyPassword(password, entity.passwordHash)) {
                return Result.failure(IllegalArgumentException("Invalid password"))
            }
            Result.success(entity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentDoctor(): Doctor? {
        return doctorDao.observeCurrentDoctor().firstOrNull()?.toDomain()
    }

    override fun observeCurrentDoctor(): Flow<Doctor?> {
        return doctorDao.observeCurrentDoctor().map { it?.toDomain() }
    }

    override suspend fun updateProfile(doctor: Doctor): Result<Unit> {
        return try {
            val existing = doctorDao.getDoctorById(doctor.id)
                ?: doctorDao.getDoctorByEmail(doctor.email)
                ?: return Result.failure(IllegalArgumentException("Doctor profile not found"))
            val updated = existing.copy(
                fullName = doctor.fullName,
                mobileNumber = doctor.mobileNumber,
                medicalRegistrationNumber = doctor.medicalRegistrationNumber,
                qualification = doctor.qualification,
                specialisation = doctor.specialisation,
                yearsOfExperience = doctor.yearsOfExperience,
                clinicName = doctor.clinicName,
                clinicAddress = doctor.clinicAddress,
                city = doctor.city,
                state = doctor.state,
                consultationType = doctor.consultationType,
                updatedAt = System.currentTimeMillis()
            )
            doctorDao.updateDoctor(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        // Local session state clears in AuthViewModel
    }

    private fun DoctorEntity.toDomain(): Doctor = Doctor(
        id = id,
        fullName = fullName,
        email = email,
        mobileNumber = mobileNumber,
        medicalRegistrationNumber = medicalRegistrationNumber,
        qualification = qualification,
        specialisation = specialisation,
        yearsOfExperience = yearsOfExperience,
        clinicName = clinicName,
        clinicAddress = clinicAddress,
        city = city,
        state = state,
        consultationType = consultationType,
        verificationStatus = verificationStatus
    )
}
