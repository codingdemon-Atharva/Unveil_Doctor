package com.example.unveildoctor.security

import com.example.unveildoctor.data.local.EphemeralSessionVault
import com.unveil.core.crypto.UnveilCryptoV2
import com.unveil.core.protocol.InferenceSource
import com.unveil.core.protocol.MaskedBriefingV2
import com.unveil.core.protocol.MaskingShieldLevel
import com.unveil.core.protocol.UnveilProtocolV2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EphemeralVaultAndProtocolSchemaTest {

    private fun sampleBrief(sessionId: String = "UNV-EPHEM1") = MaskedBriefingV2(
        sessionId = sessionId,
        generatedAtMillis = 1_760_000_000_000L,
        patientDisplayAlias = "Shanaya F24",
        presentingComplaint = "Menstrual cycle irregularity",
        maskedClinicalContext = "Masked trauma-informed context",
        traumaSensitiveFlags = listOf("Shame barrier flagged"),
        suspectedBiologicalLinks = listOf("HPA axis + hormonal shift"),
        maskingLevel = MaskingShieldLevel.LEVEL_1_CONTEXTUAL_CLINICAL,
        clinicianGuidancePrompts = listOf("Validate biologically first."),
        trustMatchCode = "8310",
        sourceRecordIds = listOf("journal:1"),
        inferenceSource = InferenceSource.LOCAL_RULE_VALIDATOR,
        safetyConfidence = 0.89,
        ephemeralTtlMinutes = 15
    )

    @Test
    fun ephemeralSessionVault_manualWipe_clearsBriefingZeroizesSessionKeyAndEmitsProof() {
        val vault = EphemeralSessionVault()
        val kp1 = UnveilCryptoV2.generateEphemeralKeyPair()
        val kp2 = UnveilCryptoV2.generateEphemeralKeyPair()
        val material = UnveilCryptoV2.deriveSessionMaterial(
            localPrivateKey = kp1.private,
            peerPublicKey = kp2.public,
            doctorPublicKeyBytes = kp1.public.encoded,
            patientPublicKeyBytes = kp2.public.encoded,
            sessionNonceHex = "0123456789abcdef0123456789abcdef"
        )

        vault.mountEphemeralBriefing(sampleBrief("UNV-SESS1"), material)
        assertNotNull(vault.activeBriefing.value)
        assertEquals(900L, vault.remainingSeconds.value)

        val receipt = vault.wipeNow(EphemeralSessionVault.TRIGGER_MANUAL)
        assertNotNull(receipt)
        assertNull(vault.activeBriefing.value)
        assertEquals(0L, vault.remainingSeconds.value)
        assertEquals("UNV-SESS1", receipt!!.sessionId)
        assertEquals(EphemeralSessionVault.TRIGGER_MANUAL, receipt.triggerReason)
        assertTrue(material.aesKeyBytes.all { it == 0.toByte() })

        val expectedProof = UnveilCryptoV2.sha256Hex(
            "WIPED:${receipt.sessionId}:${receipt.wipedAtMillis}:${receipt.triggerReason}"
        )
        assertEquals(expectedProof, receipt.proofDigestHex)
    }

    @Test
    fun ephemeralSessionVault_shortBleGrace_autoWipesBriefing() {
        val vault = EphemeralSessionVault()
        vault.mountEphemeralBriefing(sampleBrief("UNV-GRACE"))
        assertNotNull(vault.activeBriefing.value)

        vault.onBleDisconnectedGraceStart(graceMillis = 120L)
        Thread.sleep(350L)

        assertNull(vault.activeBriefing.value)
        val receipt = vault.lastWipeReceipt.value
        assertNotNull(receipt)
        assertEquals("UNV-GRACE", receipt!!.sessionId)
        assertEquals(EphemeralSessionVault.TRIGGER_BLE_DISCONNECT_GRACE_EXPIRED, receipt.triggerReason)
    }

    @Test
    fun protocolV2_zeroDoctorPullOpcodes_andPushOpcodesDistinct() {
        val opcodes = listOf(
            UnveilProtocolV2.OP_CLIENT_HELLO,
            UnveilProtocolV2.OP_SESSION_READY,
            UnveilProtocolV2.OP_PATIENT_BRIEF_PUSH,
            UnveilProtocolV2.OP_WINDOW_ACK,
            UnveilProtocolV2.OP_DOCTOR_CARE_PLAN_PUSH,
            UnveilProtocolV2.OP_EPHEMERAL_WIPED,
            UnveilProtocolV2.OP_ERROR
        )
        assertEquals(opcodes.size, opcodes.toSet().size)
    }
}
