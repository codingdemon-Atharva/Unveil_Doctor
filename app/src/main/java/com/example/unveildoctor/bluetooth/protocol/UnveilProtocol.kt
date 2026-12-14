package com.example.unveildoctor.bluetooth.protocol

import kotlinx.serialization.Serializable
import java.util.UUID

object UnveilProtocol {
    val UNVEIL_SERVICE_UUID: UUID = UUID.fromString("8f7a1000-7d6b-4c3a-9e21-6b8f2a1c0001")
    val CONTROL_CHAR_UUID: UUID = UUID.fromString("8f7a1001-7d6b-4c3a-9e21-6b8f2a1c0001")
    val DATA_CHAR_UUID: UUID = UUID.fromString("8f7a1002-7d6b-4c3a-9e21-6b8f2a1c0001")
    
    val AUTH_CHAR_UUID: UUID = CONTROL_CHAR_UUID
    val CONSENT_CHAR_UUID: UUID = CONTROL_CHAR_UUID
    
    const val PROTOCOL_VERSION = 1
}

@Serializable
data class AuthChallengeRequest(
    val doctorId: String,
    val doctorName: String,
    val nonce: String,
    val ephemeralPublicKey: String,
    val timestamp: Long
)

@Serializable
data class AuthChallengeResponse(
    val sessionRef: String,
    val patientEphemeralPublicKey: String,
    val signature: String,
    val transcriptHash: String,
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
data class PatientDataRequestMessage(
    val sessionRef: String,
    val requestId: String,
    val protocolVersion: Int,
    val requestedCategories: List<String>,
    val timestamp: Long
)

@Serializable
data class PatientDataChunkDto(
    val sessionRef: String,
    val transferId: String,
    val protocolVersion: Int,
    val category: String,
    val chunkIndex: Int,
    val totalChunks: Int,
    val payloadLength: Int,
    val encryptedPayload: String,
    val iv: String,
    val checksum: String,
    val authTag: String
)

@Serializable
data class PatientDataAckMessage(
    val sessionRef: String,
    val transferId: String,
    val chunkIndex: Int,
    val status: String, // "ACK" or "NACK"
    val errorMessage: String? = null
)

@Serializable
data class PatientTransferPayloadDto(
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
    val timestamp: Long = System.currentTimeMillis()
)
