package com.example.unveildoctor.ui.patients

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientTransferScreen(
    onBack: () -> Unit,
    viewModel: PatientTransferViewModel = hiltViewModel()
) {
    val connectionState by viewModel.connectionState.collectAsState()
    val transferProgress by viewModel.transferProgress.collectAsState()
    val transferredData by viewModel.transferredData.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.startTransfer(listOf("profile", "conditions", "history", "medications", "allergies", "health_records", "journal", "consultations"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Patient Records", color = Color.White) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back", color = UnveilCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UnveilNavyBackground)
            )
        },
        containerColor = UnveilNavyBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Transfer Progress & Performance Metrics Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UnveilSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (transferProgress.hasError) "Error: ${transferProgress.statusMessage}" else "Status: ${transferProgress.statusMessage}",
                            fontWeight = FontWeight.Bold,
                            color = if (transferProgress.hasError) Color.Red else Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text("${transferProgress.progressPercent.toInt()}%", color = if (transferProgress.hasError) Color.Red else UnveilCyan, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { transferProgress.progressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = if (transferProgress.hasError) Color.Red else UnveilCyan,
                        trackColor = UnveilPrimaryNavy
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Chunks Received: ${transferProgress.currentChunk} / ${transferProgress.totalChunks}", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                        Text("Total Bytes: ${transferProgress.totalBytesReceived} B", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Speed: ${transferProgress.transferSpeedBytesPerSec.toInt()} B/s", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                        Text("ETA: ${transferProgress.estimatedRemainingSeconds}s", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                    }
                    if (connectionState is BluetoothConnectionState.Transferring || transferProgress.hasError) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { viewModel.cancelTransfer() }) {
                                Text("Cancel / Retry", color = Color.Red)
                            }
                        }
                    }
                }
            }

            // Transferred Data Display
            if (transferredData == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(color = UnveilCyan)
                        Text("Receiving and validating actual patient records...", color = UnveilLightText)
                    }
                }
            } else {
                val data = transferredData!!
                val formattedDate = remember(data.timestamp) {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(data.timestamp))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = UnveilSurface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Session Reference: ${data.sessionRef}", fontWeight = FontWeight.Bold, color = UnveilCyan)
                                Text("Received & Validated At: $formattedDate", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                                Text("Storage: Temporary Session Storage (Privacy Protected)", style = MaterialTheme.typography.bodySmall, color = UnveilGreen)
                            }
                        }
                    }

                    // 1. Patient Profile
                    item {
                        CategorySectionCard(
                            title = "Patient Profile",
                            items = data.patientProfile.map { "${it.key}: ${it.value}" }
                        )
                    }

                    // 2. Medical Conditions
                    item {
                        CategorySectionCard(
                            title = "Medical Conditions",
                            items = data.medicalConditions
                        )
                    }

                    // 3. Medical History
                    item {
                        CategorySectionCard(
                            title = "Medical History",
                            items = data.medicalHistory
                        )
                    }

                    // 4. Medications
                    item {
                        CategorySectionCard(
                            title = "Medications",
                            items = data.medications
                        )
                    }

                    // 5. Allergies
                    item {
                        CategorySectionCard(
                            title = "Allergies",
                            items = data.allergies
                        )
                    }

                    // 6. Health Reports & Records
                    item {
                        CategorySectionCard(
                            title = "Health Reports & Records",
                            items = data.healthRecords
                        )
                    }

                    // 7. Approved Journal Entries
                    item {
                        CategorySectionCard(
                            title = "Approved Journal Entries",
                            items = data.approvedJournalEntries
                        )
                    }

                    // 8. Previous Consultations
                    item {
                        CategorySectionCard(
                            title = "Previous Consultations",
                            items = data.previousConsultations
                        )
                    }

                    // 9. Patient-Reported Information
                    item {
                        CategorySectionCard(
                            title = "Patient-Reported Information",
                            items = data.patientReportedInfo.map { "${it.key}: ${it.value}" }
                        )
                    }

                    // 10. Existing Medical Records
                    item {
                        CategorySectionCard(
                            title = "Existing Medical Records",
                            items = data.existingMedicalRecords
                        )
                    }

                    // 11. AI-Generated Observations (Explicitly distinguished)
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF332b00))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300))
                                    Text("AI-Generated Observations", fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))
                                }
                                Text("Note: AI-generated observations are assistive insights and do NOT represent confirmed medical facts.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                data.aiGeneratedObservations.forEach { obs ->
                                    Text("• $obs", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                            }
                        }
                    }

                    // 12. Doctor-Entered Notes
                    item {
                        CategorySectionCard(
                            title = "Doctor-Entered Notes",
                            items = data.doctorEnteredNotes.ifEmpty { listOf("No doctor-entered notes in this session.") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySectionCard(title: String, items: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = UnveilSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, color = UnveilCyan, style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(color = UnveilPrimaryNavy)
            if (items.isEmpty()) {
                Text("None available / Not provided", color = UnveilLightText, style = MaterialTheme.typography.bodyMedium)
            } else {
                items.forEach { item ->
                    Text(text = "• $item", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
