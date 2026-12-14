package com.example.unveildoctor.ui.consultation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unveildoctor.bluetooth.session.BluetoothRepositoryImpl
import com.example.unveildoctor.data.repository.ConsultationRepositoryImpl
import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.domain.model.VitalSigns
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultationScreen(onBack: () -> Unit) {
    val bluetoothRepo = remember { BluetoothRepositoryImpl() }
    val consultationRepo = remember { ConsultationRepositoryImpl() }
    val vitals by bluetoothRepo.vitalSignsStream.collectAsState(initial = VitalSigns(72, 120, 80, 98, 36.6f))
    val coroutineScope = rememberCoroutineScope()

    var diagnosis by remember { mutableStateOf("") }
    var prescription by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Active Consultation") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Live Telemetry Vitals", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("HR: ${vitals.heartRate} | BP: ${vitals.bloodPressureSystolic}/${vitals.bloodPressureDiastolic} | SpO2: ${vitals.bloodOxygenSpO2}% | Temp: ${vitals.temperatureCelsius}°C")
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Clinical Notes") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = diagnosis,
                onValueChange = { diagnosis = it },
                label = { Text("Diagnosis") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = prescription,
                onValueChange = { prescription = it },
                label = { Text("Prescription") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    coroutineScope.launch {
                        consultationRepo.saveConsultation(
                            ConsultationRecord(
                                id = System.currentTimeMillis().toString(),
                                patientId = "1",
                                notes = notes,
                                vitalSigns = vitals,
                                diagnosis = diagnosis,
                                prescription = prescription
                            )
                        )
                        saved = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saved) "Consultation Saved!" else "Save Consultation")
            }
        }
    }
}
