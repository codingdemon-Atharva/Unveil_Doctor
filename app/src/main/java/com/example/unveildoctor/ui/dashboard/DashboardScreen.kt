package com.example.unveildoctor.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.model.ConsultationRecord
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryPillBadge
import com.unveil.core.theme.SanctuaryPrimaryButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SanctuaryColors.MintWash),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = doctor?.fullName?.take(1)?.uppercase() ?: "D",
                                color = SanctuaryColors.DoctorPineHeader,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Dr. ${doctor?.fullName ?: "Clinician"}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = SanctuaryColors.EspressoInk
                            )
                            Text(
                                text = doctor?.specialisation ?: "Passive BLE V2 Receiver",
                                fontSize = 12.sp,
                                color = SanctuaryColors.MochaMuted
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = SanctuaryColors.MochaMuted)
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = SanctuaryColors.DoctorPineHeader)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SanctuaryColors.WarmCupCream)
            )
        }
    ) { padding ->
        if (uiState.isLoading && doctor == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SanctuaryColors.DoctorPineHeader)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SanctuaryColors.WarmCupCream)
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SanctuaryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = SanctuaryColors.DoctorPineHeader.copy(alpha = 0.25f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "CLINICAL SANCTUARY DESK",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp,
                                    color = SanctuaryColors.DoctorPineHeader
                                )
                                Text(
                                    text = "Dr. ${doctor?.fullName ?: "Practitioner"}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SanctuaryColors.EspressoInk
                                )
                            }
                            VerificationBadge(status = doctor?.verificationStatus ?: "PENDING")
                        }

                        if (!doctor?.clinicName.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = SanctuaryColors.DoctorPineHeader,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${doctor?.clinicName}, ${doctor?.city}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SanctuaryColors.MochaMuted
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        SanctuaryPrimaryButton(
                            text = "Show Clinic QR · Receive Brief",
                            onClick = onNavigateToPatientConnection,
                            icon = Icons.Default.QrCode2,
                            containerColor = SanctuaryColors.DoctorPineHeader,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Sessions",
                            value = consultations.size.toString(),
                            icon = Icons.Default.MedicalServices,
                            accentColor = SanctuaryColors.DoctorPineHeader
                        )
                        OverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Vault Retention",
                            value = "0-Day",
                            icon = Icons.Default.Shield,
                            accentColor = SanctuaryColors.MatchaSage
                        )
                        OverviewCard(
                            modifier = Modifier.weight(1f),
                            title = "Credential",
                            value = if (doctor?.verificationStatus == "VERIFIED") "Verified" else "Active",
                            icon = Icons.Default.Verified,
                            accentColor = SanctuaryColors.CaramelWarmth
                        )
                    }
                }

                item {
                    Text(
                        text = "CLINIC WORKFLOW",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = SanctuaryColors.MochaMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "Clinic QR Hub",
                            icon = Icons.Default.QrCode2,
                            onClick = onNavigateToPatientConnection
                        )
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "Session Policy",
                            icon = Icons.AutoMirrored.Filled.ListAlt,
                            onClick = onNavigateToPatients
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "Care Plan Notes",
                            icon = Icons.Default.Healing,
                            onClick = onNavigateToConsultation
                        )
                        QuickActionButton(
                            modifier = Modifier.weight(1f),
                            title = "My Credentials",
                            icon = Icons.Default.Person,
                            onClick = onNavigateToProfile
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Session History (${patients.size} local notes)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryColors.EspressoInk
                        )
                        TextButton(onClick = onNavigateToConsultation) {
                            Text("New Note", color = SanctuaryColors.DoctorPineHeader)
                        }
                    }
                }

                if (consultations.isEmpty()) {
                    item {
                        SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = SanctuaryColors.MochaMuted,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ready for passive patient push",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SanctuaryColors.EspressoInk
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Open Clinic QR Hub on your desk. When a patient scans and pushes, their masked briefing opens temporarily and auto-wipes after the visit.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SanctuaryColors.MochaMuted,
                                    textAlign = TextAlign.Center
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
    SanctuaryCard(
        modifier = modifier,
        contentPadding = 12.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = SanctuaryColors.MochaMuted
            )
            Icon(
                icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = SanctuaryColors.EspressoInk
        )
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
        modifier = modifier.height(54.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SanctuaryColors.ParchmentBorder),
        colors = ButtonDefaults.buttonColors(
            containerColor = SanctuaryColors.OatMilkWhite,
            contentColor = SanctuaryColors.EspressoInk
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = SanctuaryColors.DoctorPineHeader,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = SanctuaryColors.EspressoInk
            )
        }
    }
}

@Composable
fun ConsultationItemCard(consultation: ConsultationRecord) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()) }
    val dateStr = dateFormat.format(Date(consultation.timestamp))

    SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = consultation.diagnosis.ifBlank { "Consultation Note" },
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = SanctuaryColors.DoctorPineHeader
            )
            Text(
                text = dateStr,
                style = MaterialTheme.typography.bodyMedium,
                color = SanctuaryColors.MochaMuted
            )
        }
        if (consultation.notes.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = consultation.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = SanctuaryColors.EspressoInk
            )
        }
    }
}

@Composable
fun VerificationBadge(status: String) {
    val (bg, fg, text) = when (status) {
        "VERIFIED" -> Triple(SanctuaryColors.MintWash, SanctuaryColors.MatchaSage, "VERIFIED")
        "PENDING" -> Triple(SanctuaryColors.CaramelWash, SanctuaryColors.CaramelWarmth, "PENDING")
        "REJECTED" -> Triple(SanctuaryColors.TerracottaWash, SanctuaryColors.TerracottaAlert, "REJECTED")
        else -> Triple(SanctuaryColors.SecondaryFoam, SanctuaryColors.MochaMuted, "CLINICIAN")
    }
    SanctuaryPillBadge(text = text, containerColor = bg, contentColor = fg)
}
