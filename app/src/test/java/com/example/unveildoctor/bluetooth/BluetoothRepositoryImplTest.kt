package com.example.unveildoctor.bluetooth

import com.example.unveildoctor.bluetooth.session.BluetoothRepositoryImpl
import com.example.unveildoctor.data.local.EphemeralSessionVault
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothRepositoryImplTest {

    @Test
    fun prepareClinicQrSession_generatesValidPayloadAndNonce() = runBlocking {
        val vault = EphemeralSessionVault()
        val repo = BluetoothRepositoryImpl(
            context = android.app.Application(),
            ephemeralSessionVault = vault
        )

        val doctor = Doctor(
            id = 1,
            fullName = "Ananya Sharma",
            email = "ananya@unveil.org",
            mobileNumber = "+919876543210",
            medicalRegistrationNumber = "MCI-9988",
            qualification = "MD",
            specialisation = "Integrative Health",
            yearsOfExperience = 10,
            clinicName = "Lotus Care Desk",
            clinicAddress = "123 Sanctuary Way",
            city = "Bangalore",
            state = "Karnataka",
            consultationType = "In-Clinic",
            verificationStatus = "VERIFIED"
        )

        val qr = repo.prepareClinicQrSession(doctor)
        assertNotNull(qr)
        assertEquals("Dr. Ananya Sharma", qr.doctorDisplayName)
        assertEquals("Lotus Care Desk", qr.clinicName)
        assertEquals("Integrative Health", qr.clinicSpecialty)
        assertEquals(32, qr.sessionNonceHex.length)
        assertTrue(qr.doctorEphemeralPubKeyBase64.isNotBlank())
        assertEquals(qr, repo.activeClinicQr.value)
    }

    @Test
    fun disconnect_resetsStateAndProgressCleanly() = runBlocking {
        val vault = EphemeralSessionVault()
        val repo = BluetoothRepositoryImpl(
            context = android.app.Application(),
            ephemeralSessionVault = vault
        )

        repo.disconnect()

        val state = repo.connectionState.first()
        assertEquals(BluetoothConnectionState.Disconnected, state)
        val progress = repo.transferProgress.first()
        assertEquals(0, progress.currentChunk)
        assertEquals("Waiting for Patient Push", progress.statusMessage)
    }
}
