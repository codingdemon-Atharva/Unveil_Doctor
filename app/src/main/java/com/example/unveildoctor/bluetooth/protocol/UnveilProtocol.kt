package com.example.unveildoctor.bluetooth.protocol

import kotlinx.serialization.Serializable
import java.util.UUID

object UnveilProtocol {
    val UNVEIL_SERVICE_UUID: UUID = UUID.fromString("8f7a1000-7d6b-4c3a-9e21-6b8f2a1c0001")
    val CONTROL_CHAR_UUID: UUID = UUID.fromString("8f7a1001-7d6b-4c3a-9e21-6b8f2a1c0001")
    val DATA_CHAR_UUID: UUID = UUID.fromString("8f7a1002-7d6b-4c3a-9e21-6b8f2a1c0001")
    
    // Legacy mappings for compatibility
    val AUTH_CHAR_UUID: UUID = CONTROL_CHAR_UUID
    val CONSENT_CHAR_UUID: UUID = CONTROL_CHAR_UUID
}

@Serializable
data class AuthChallengeRequest(
    val doctorId: String,
    val nonce: String,
    val timestamp: Long
)

@Serializable
data class AuthChallengeResponse(
    val sessionRef: String,
    val signature: String,
    val success: Boolean
)

@Serializable
data class ConsentRequestMessage(
    val doctorId: String,
    val doctorName: String,
    val sessionRef: String,
    val timestamp: Long,
    val requestedCategories: List<String>
)

@Serializable
data class ConsentResponseMessage(
    val sessionRef: String,
    val approved: Boolean,
    val timestamp: Long,
    val approvedCategories: List<String>
)

@Serializable
data class PatientTransferPayloadDto(
    val sessionRef: String,
    val patientReportedInfo: Map<String, String>,
    val existingMedicalRecords: List<String>,
    val aiGeneratedObservations: List<String>,
    val doctorEnteredNotes: List<String>,
    val medications: List<String>,
    val allergies: List<String>,
    val timestamp: Long
)

@Serializable
data class TransferChunkDto(
    val sessionRef: String,
    val chunkIndex: Int,
    val totalChunks: Int,
    val chunkDataJson: String,
    val checksum: String
)
