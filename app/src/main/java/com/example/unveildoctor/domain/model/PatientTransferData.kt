package com.example.unveildoctor.domain.model

data class PatientTransferData(
    val sessionRef: String,
    val patientProfile: Map<String, String> = emptyMap(),
    val medicalConditions: List<String> = emptyList(),
    val medicalHistory: List<String> = emptyList(),
    val medications: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val healthRecords: List<String> = emptyList(),
    val approvedJournalEntries: List<String> = emptyList(),
    val previousConsultations: List<String> = emptyList(),
    val patientReportedInfo: Map<String, String> = emptyMap(),
    val existingMedicalRecords: List<String> = emptyList(),
    val aiGeneratedObservations: List<String> = emptyList(),
    val doctorEnteredNotes: List<String> = emptyList(),
    val timestamp: Long
)

data class TransferProgress(
    val currentChunk: Int,
    val totalChunks: Int,
    val progressPercent: Float,
    val statusMessage: String,
    val totalBytesReceived: Long = 0L,
    val transferSpeedBytesPerSec: Float = 0f,
    val estimatedRemainingSeconds: Int = 0,
    val hasError: Boolean = false
)
