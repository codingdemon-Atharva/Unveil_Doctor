package com.example.unveildoctor.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.feature.profile.viewmodel.ProfileViewModel
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryDivider
import com.unveil.core.theme.SanctuaryPillBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val doctor = uiState.doctor

    Scaffold(
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = { Text("Clinician Profile", color = SanctuaryColors.EspressoInk, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = SanctuaryColors.EspressoInk)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Text("Logout", color = SanctuaryColors.TerracottaAlert, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SanctuaryColors.WarmCupCream)
            )
        }
    ) { padding ->
        if (doctor == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SanctuaryColors.WarmCupCream)
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No doctor profile found. Please register or sign in.", color = SanctuaryColors.MochaMuted)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SanctuaryColors.WarmCupCream)
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = doctor.fullName,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = SanctuaryColors.DoctorPineHeader
                            )
                            VerificationBadge(status = doctor.verificationStatus)
                        }
                        SanctuaryDivider()
                        ProfileDetailLine("Email", doctor.email)
                        ProfileDetailLine("Mobile", doctor.mobileNumber)
                        ProfileDetailLine("Medical Registration No", doctor.medicalRegistrationNumber)
                        ProfileDetailLine("Qualification", doctor.qualification)
                        ProfileDetailLine("Specialisation", doctor.specialisation)
                        ProfileDetailLine("Experience", "${doctor.yearsOfExperience} years")
                        ProfileDetailLine("Clinic / Hospital", doctor.clinicName)
                        ProfileDetailLine("Address", "${doctor.clinicAddress}, ${doctor.city}, ${doctor.state}")
                        ProfileDetailLine("Consultation Type", doctor.consultationType)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = SanctuaryColors.MochaMuted)
        Text(
            text = value.ifBlank { "Not specified" },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = SanctuaryColors.EspressoInk
        )
    }
}

@Composable
fun VerificationBadge(status: String) {
    val (bg, fg, text) = when (status) {
        "VERIFIED" -> Triple(SanctuaryColors.MintWash, SanctuaryColors.MatchaSage, "VERIFIED")
        "PENDING" -> Triple(SanctuaryColors.CaramelWash, SanctuaryColors.CaramelWarmth, "PENDING")
        "REJECTED" -> Triple(SanctuaryColors.TerracottaWash, SanctuaryColors.TerracottaAlert, "REJECTED")
        else -> Triple(SanctuaryColors.SecondaryFoam, SanctuaryColors.MochaMuted, "NOT VERIFIED")
    }
    SanctuaryPillBadge(
        text = text,
        containerColor = bg,
        contentColor = fg
    )
}
