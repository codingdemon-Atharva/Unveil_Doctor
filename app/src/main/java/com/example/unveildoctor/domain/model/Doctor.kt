package com.example.unveildoctor.domain.model

data class Doctor(
    val id: Long = 0L,
    val fullName: String,
    val email: String,
    val mobileNumber: String,
    val medicalRegistrationNumber: String,
    val qualification: String,
    val specialisation: String,
    val yearsOfExperience: Int,
    val clinicName: String,
    val clinicAddress: String,
    val city: String,
    val state: String,
    val consultationType: String,
    val verificationStatus: String // NOT_VERIFIED, PENDING, VERIFIED, REJECTED
)
