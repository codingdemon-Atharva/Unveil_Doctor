package com.example.unveildoctor.ui.consultation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.model.ConsultationRecord
import com.example.unveildoctor.domain.model.VitalSigns
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryPrimaryButton
import com.unveil.core.theme.sanctuaryTextFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsultationScreen(
    onBack: () -> Unit,
    viewModel: ConsultationViewModel = hiltViewModel()
) {
    val vitals by viewModel.vitalSignsStream.collectAsState(initial = VitalSigns(72, 120, 80, 98, 36.6f))

    var diagnosis by remember { mutableStateOf("") }
    var prescription by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Consultation Care Plan",
                        color = SanctuaryColors.EspressoInk,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = SanctuaryColors.EspressoInk)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SanctuaryColors.WarmCupCream)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SanctuaryColors.WarmCupCream)
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SanctuaryCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SanctuaryColors.MintWash,
                borderColor = SanctuaryColors.MatchaSage.copy(alpha = 0.25f)
            ) {
                Text(
                    text = "Clinical Session Vitals",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = SanctuaryColors.DoctorPineHeader
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "HR: ${vitals.heartRate} bpm · BP: ${vitals.bloodPressureSystolic}/${vitals.bloodPressureDiastolic} · SpO2: ${vitals.bloodOxygenSpO2}% · Temp: ${vitals.temperatureCelsius}°C",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuaryColors.EspressoInk
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Trauma-Informed Guidance & Clinical Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
            )

            OutlinedTextField(
                value = diagnosis,
                onValueChange = { diagnosis = it },
                label = { Text("Biological Assessment & Explanation") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
            )

            OutlinedTextField(
                value = prescription,
                onValueChange = { prescription = it },
                label = { Text("Take-Home Care / Counseling Recommendation") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
            )

            SanctuaryPrimaryButton(
                text = if (saved) "Care Plan Saved Locally" else "Save Care Plan Note",
                onClick = {
                    viewModel.saveConsultation(
                        ConsultationRecord(
                            id = System.currentTimeMillis().toString(),
                            patientId = "session",
                            notes = notes,
                            vitalSigns = vitals,
                            diagnosis = diagnosis,
                            prescription = prescription
                        )
                    ) {
                        saved = true
                    }
                },
                containerColor = SanctuaryColors.DoctorPineHeader,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
