package com.example.unveildoctor.domain.model

data class VitalSigns(
    val heartRate: Int,
    val bloodPressureSystolic: Int,
    val bloodPressureDiastolic: Int,
    val bloodOxygenSpO2: Int,
    val temperatureCelsius: Float,
    val timestamp: Long = System.currentTimeMillis()
)
