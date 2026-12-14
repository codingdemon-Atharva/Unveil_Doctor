package com.example.unveildoctor.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.feature.profile.viewmodel.ProfileViewModel
import com.example.unveildoctor.ui.theme.UnveilCyan
import com.example.unveildoctor.ui.theme.UnveilGreen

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
        topBar = {
            TopAppBar(
                title = { Text("Doctor Profile") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.logout()
                        onLogout()
                    }) {
                        Text("Logout", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { padding ->
        if (doctor == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No doctor profile found. Please register or sign in.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = doctor.fullName,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                color = UnveilCyan
                            )
                            VerificationBadge(status = doctor.verificationStatus)
                        }
                        HorizontalDivider()
                        Text(text = "Email: ${doctor.email}")
                        Text(text = "Mobile: ${doctor.mobileNumber}")
                        Text(text = "Medical Registration No: ${doctor.medicalRegistrationNumber}")
                        Text(text = "Qualification: ${doctor.qualification}")
                        Text(text = "Specialisation: ${doctor.specialisation}")
                        Text(text = "Experience: ${doctor.yearsOfExperience} years")
                        Text(text = "Clinic / Hospital: ${doctor.clinicName}")
                        Text(text = "Address: ${doctor.clinicAddress}, ${doctor.city}, ${doctor.state}")
                        Text(text = "Consultation Type: ${doctor.consultationType}")
                    }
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
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
