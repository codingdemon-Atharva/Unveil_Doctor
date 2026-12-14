package com.example.unveildoctor.domain.model

data class PatientTransferData(
    val sessionRef: String,
    val patientReportedInfo: Map<String, String>,
    val existingMedicalRecords: List<String>,
    val aiGeneratedObservations: List<String>, // Note: Do not represent as confirmed medical facts
    val doctorEnteredNotes: List<String>,
    val medications: List<String>,
    val allergies: List<String>,
    val timestamp: Long
)

data class TransferProgress(
    val currentChunk: Int,
    val totalChunks: Int,
    val progressPercent: Float,
    val statusMessage: String
)
