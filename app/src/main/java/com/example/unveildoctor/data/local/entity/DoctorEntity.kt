package com.example.unveildoctor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "doctors")
data class DoctorEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val fullName: String,
    val email: String,
    val mobileNumber: String,
    val passwordHash: String,
    val medicalRegistrationNumber: String,
    val qualification: String,
    val specialisation: String,
    val yearsOfExperience: Int,
    val clinicName: String,
    val clinicAddress: String,
    val city: String,
    val state: String,
    val consultationType: String,
    val verificationStatus: String, // NOT_VERIFIED, PENDING, VERIFIED, REJECTED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
