package com.example.unveildoctor.ui.patients

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientsScreen(
    onBack: () -> Unit,
    viewModel: PatientsViewModel = hiltViewModel()
) {
    val patients by viewModel.patients.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Ephemeral Session Log",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SanctuaryColors.WarmCupCream)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SanctuaryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SanctuaryColors.MintWash,
                    borderColor = SanctuaryColors.DoctorPineHeader.copy(alpha = 0.28f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, null, tint = SanctuaryColors.DoctorPineHeader)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "Zero-Retention Privacy Protocol",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryColors.DoctorPineHeader
                            )
                            Text(
                                "Patient-pushed briefings are held in RAM only and automatically wiped after the 15-minute appointment. No permanent browsing or raw diaries are ever stored here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuaryColors.EspressoInk
                            )
                        }
                    }
                }
            }

            if (patients.isEmpty()) {
                item {
                    SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "No active patient session records",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryColors.EspressoInk
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Use the Clinic QR Hub when a patient is ready to push a masked consultation briefing.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryColors.MochaMuted
                        )
                    }
                }
            } else {
                items(patients) { patient ->
                    SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = patient.name,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryColors.EspressoInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Age: ${patient.age} | Gender: ${patient.gender}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryColors.MochaMuted
                        )
                        Text(
                            text = "Context: ${patient.medicalHistory}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryColors.EspressoInk
                        )
                    }
                }
            }
        }
    }
}
