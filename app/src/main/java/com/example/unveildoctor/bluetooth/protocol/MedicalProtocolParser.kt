package com.example.unveildoctor.bluetooth.protocol

import com.example.unveildoctor.domain.model.VitalSigns

class MedicalProtocolParser {
    fun parsePacket(packet: ByteArray): VitalSigns? {
        if (packet.size < 8) return null
        // Simulated parsing protocol for medical telemetry packets
        val heartRate = packet[0].toInt() and 0xFF
        val systolic = packet[1].toInt() and 0xFF
        val diastolic = packet[2].toInt() and 0xFF
        val spo2 = packet[3].toInt() and 0xFF
        val temp = ((packet[4].toInt() and 0xFF) + 360) / 10f

        return VitalSigns(
            heartRate = if (heartRate in 40..200) heartRate else 75,
            bloodPressureSystolic = if (systolic in 80..180) systolic else 120,
            bloodPressureDiastolic = if (diastolic in 50..120) diastolic else 80,
            bloodOxygenSpO2 = if (spo2 in 70..100) spo2 else 98,
            temperatureCelsius = temp
        )
    }
}
