package com.example.unveildoctor.domain.model

data class ConsultationRecord(
    val id: String,
    val patientId: String,
    val notes: String,
    val vitalSigns: VitalSigns?,
    val diagnosis: String,
    val prescription: String,
    val timestamp: Long = System.currentTimeMillis()
)
