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
        viewModel.startTransfer()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Patient Data Transfer", color = Color.White) },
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
            // Transfer Progress Card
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
                        Text("Transfer Status: ${transferProgress.statusMessage}", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("${transferProgress.progressPercent.toInt()}%", color = UnveilCyan, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { transferProgress.progressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = UnveilCyan,
                        trackColor = UnveilPrimaryNavy
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Chunk ${transferProgress.currentChunk} of ${transferProgress.totalChunks}", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                        if (connectionState is BluetoothConnectionState.Transferring) {
                            TextButton(onClick = { viewModel.cancelTransfer() }) {
                                Text("Cancel", color = Color.Red)
                            }
                        }
                    }
                }
            }

            // Transferred Data Display (Separated & Temporary Session Storage)
            if (transferredData == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(color = UnveilCyan)
                        Text("Awaiting secure encrypted payload...", color = UnveilLightText)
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
                                Text("Timestamp: $formattedDate", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                                Text("Storage: Temporary Session Storage (Privacy Protected)", style = MaterialTheme.typography.bodySmall, color = UnveilGreen)
                            }
                        }
                    }

                    // 1. Patient-Reported Information
                    item {
                        CategorySectionCard(
                            title = "1. Patient-Reported Information",
                            items = data.patientReportedInfo.map { "${it.key}: ${it.value}" }
                        )
                    }

                    // 2. Existing Medical Records
                    item {
                        CategorySectionCard(
                            title = "2. Existing Medical Records",
                            items = data.existingMedicalRecords + data.medications + data.allergies
                        )
                    }

                    // 3. AI-Generated Observations (Explicitly distinguished)
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF332b00))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300))
                                    Text("3. AI-Generated Observations", fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))
                                }
                                Text("Note: AI-generated observations are assistive insights and do NOT represent confirmed medical facts.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                data.aiGeneratedObservations.forEach { obs ->
                                    Text("• $obs", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                            }
                        }
                    }

                    // 4. Doctor-Entered Notes
                    item {
                        CategorySectionCard(
                            title = "4. Doctor-Entered Notes",
                            items = data.doctorEnteredNotes.ifEmpty { listOf("No doctor-entered notes in this transfer session.") }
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
                Text("None provided", color = UnveilLightText, style = MaterialTheme.typography.bodyMedium)
            } else {
                items.forEach { item ->
                    Text(text = "• $item", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
