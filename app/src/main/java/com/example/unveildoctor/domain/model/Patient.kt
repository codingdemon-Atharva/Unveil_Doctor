package com.example.unveildoctor.domain.model

data class Patient(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val medicalHistory: String,
    val contactNumber: String,
    val createdAt: Long = System.currentTimeMillis()
)
