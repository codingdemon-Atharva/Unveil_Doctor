package com.example.unveildoctor.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToPatients: () -> Unit,
    onNavigateToConsultation: () -> Unit,
    onNavigateToPatientConnection: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val doctor = uiState.doctor
    val patients = uiState.patients
    val consultations = uiState.consultations

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(UnveilCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = doctor?.fullName?.take(1)?.uppercase() ?: "D",
                                color = UnveilCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Dr. ${doctor?.fullName ?: "Doctor"}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = doctor?.specialisation ?: "Clinical Practitioner",
                                fontSize = 12.sp,
                                color = UnveilLightText
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = UnveilLightText)
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = UnveilCyan)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = UnveilNavyBackground)
            )
        },
        containerColor = UnveilNavyBackground
    ) { padding ->
        if (uiState.isLoading && doctor == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = UnveilCyan)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Greeting & Status Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = UnveilSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Welcome back,",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = UnveilLightText
                                    )
                                    Text(
                                        text = "Dr. ${doctor?.fullName ?: "Practitioner"}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                VerificationBadge(status = doctor?.verificationStatus ?: "PENDING")
                            }

                            if (!doctor?.clinicName.isNullOrBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = UnveilCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${doctor.clinicName}, ${doctor.city}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = UnveilLightText
                                    )
                                }
                            }
                        }
                    }
                }

                // Overview Cards (Consultations, Patients, Status)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Consultations",
                            value = consultations.size.toString(),
                            icon = Icons.Default.MedicalServices,
                            accentColor = UnveilCyan
                        )
                        OverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Patients",
                            value = patients.size.toString(),
                            icon = Icons.Default.People,
                            accentColor = UnveilGreen
                        )
                        OverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Status",
                            value = if (doctor?.verificationStatus == "VERIFIED") "Verified" else "Pending",
                            icon = Icons.Default.Verified,
                            accentColor = if (doctor?.verificationStatus == "VERIFIED") UnveilGreen else Color(0xFFFFC107)
                        )
                    }
                }

                // Quick Actions
                item {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "Connect Patient",
                            icon = Icons.Default.BluetoothConnected,
                            onClick = onNavigateToPatientConnection
                        )
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "View Patients",
                            icon = Icons.Default.ListAlt,
                            onClick = onNavigateToPatients
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "Consultation",
                            icon = Icons.Default.Healing,
                            onClick = onNavigateToConsultation
                        )
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "My Profile",
                            icon = Icons.Default.Person,
                            onClick = onNavigateToProfile
                        )
                    }
                }

                // Recent Consultation Activity
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Consultation Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        TextButton(onClick = onNavigateToConsultation) {
                            Text("View All", color = UnveilCyan)
                        }
                    }
                }

                if (consultations.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = UnveilSurface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = UnveilLightText,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No recent consultations recorded",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = UnveilLightText,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Start a consultation session to record patient vitals, diagnosis, and prescription notes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = UnveilLightText.copy(alpha = 0.7f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(consultations.take(5)) { consultation ->
                        ConsultationItemCard(consultation = consultation)
                    }
                }
            }
        }
    }
}

@Composable
fun OverviewCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = UnveilSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = UnveilLightText
                )
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun QuickActionButton(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = UnveilSurface)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = UnveilCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun ConsultationItemCard(consultation: ConsultationRecord) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()) }
    val dateStr = dateFormat.format(Date(consultation.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = UnveilSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Diagnosis: ${if (consultation.diagnosis.isNotBlank()) consultation.diagnosis else "General Consultation"}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = UnveilCyan
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = UnveilLightText
                )
            }
            if (consultation.notes.isNotBlank()) {
                Text(
                    text = "Notes: ${consultation.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = UnveilLightText
                )
            }
            consultation.vitalSigns?.let { vitals ->
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("HR: ${vitals.heartRate} bpm", style = MaterialTheme.typography.labelSmall, color = UnveilGreen)
                    Text("BP: ${vitals.bloodPressureSystolic}/${vitals.bloodPressureDiastolic}", style = MaterialTheme.typography.labelSmall, color = UnveilGreen)
                    Text("SpO2: ${vitals.bloodOxygenSpO2}%", style = MaterialTheme.typography.labelSmall, color = UnveilGreen)
                }
            }
        }
    }
}

@Composable
fun VerificationBadge(status: String) {
    val (color, text) = when (status) {
        "VERIFIED" -> UnveilGreen to "VERIFIED"
        "PENDING" -> Color(0xFFFFC107) to "PENDING"
        "REJECTED" -> Color(0xFFFF5252) to "REJECTED"
        else -> Color.Gray to "NOT VERIFIED"
    }
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
