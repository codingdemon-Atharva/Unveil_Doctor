package com.example.unveildoctor.ui.patients

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.model.ConsentCategory
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientConsentScreen(
    onBack: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    viewModel: PatientConsentViewModel = hiltViewModel()
) {
    val connectionState by viewModel.connectionState.collectAsState()
    val transferredData by viewModel.transferredData.collectAsState()

    val selectedCategories = remember { mutableStateMapOf<ConsentCategory, Boolean>().apply {
        ConsentCategory.entries.forEach { category ->
            put(category, category == ConsentCategory.BASIC_INFO || category == ConsentCategory.CONDITIONS)
        }
    }}

    LaunchedEffect(connectionState) {
        if (connectionState is BluetoothConnectionState.ConsentApproved ||
            connectionState is BluetoothConnectionState.ConsentPartiallyApproved) {
            onNavigateToTransfer()
        }
    }

    val isWaitingOrTransferring = connectionState is BluetoothConnectionState.RequestSent ||
            connectionState is BluetoothConnectionState.WaitingForPatient ||
            connectionState is BluetoothConnectionState.ConsentApproved ||
            connectionState is BluetoothConnectionState.ConsentPartiallyApproved ||
            connectionState is BluetoothConnectionState.Transferring

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Consent & Data Request", color = Color.White) },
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
            // Doctor Request Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UnveilSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = UnveilCyan, modifier = Modifier.size(32.dp))
                    Column {
                        Text("Requesting Doctor: Dr. House", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Session Ref: SECURE-SESS-84920", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                        Text("Select categories and request patient approval", style = MaterialTheme.typography.bodySmall, color = UnveilGreen)
                    }
                }
            }

            if (isWaitingOrTransferring) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = UnveilSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = UnveilCyan, modifier = Modifier.size(28.dp))
                        Column {
                            val statusText = when (connectionState) {
                                is BluetoothConnectionState.RequestSent -> "DATA_REQUEST_SENT: Waiting for patient..."
                                is BluetoothConnectionState.WaitingForPatient -> "CONSENT_RESPONSE_RECEIVED: Processing approval..."
                                is BluetoothConnectionState.ConsentApproved, is BluetoothConnectionState.ConsentPartiallyApproved -> "APPROVED_CATEGORIES_RECEIVED: Starting transfer..."
                                is BluetoothConnectionState.Transferring -> "DATA_TRANSFER_STARTED: Receiving chunks..."
                                else -> "Waiting for patient consent..."
                            }
                            Text(statusText, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Secure BLE session active", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                        }
                    }
                }
            }

            Text(
                text = "Select Information Categories to Request:",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )

            // Categories list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ConsentCategory.entries) { category ->
                    val isChecked = selectedCategories[category] ?: false
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = UnveilSurface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = category.displayName, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(text = category.description, style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                            }
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { selectedCategories[category] = it },
                                colors = CheckboxDefaults.colors(checkedColor = UnveilCyan, uncheckedColor = UnveilLightText),
                                enabled = !isWaitingOrTransferring
                            )
                        }
                    }
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onBack()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isWaitingOrTransferring,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val approvedList = selectedCategories.filter { it.value }.keys.toList()
                        viewModel.requestConsent(approvedList)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !isWaitingOrTransferring,
                    colors = ButtonDefaults.buttonColors(containerColor = UnveilCyan)
                ) {
                    Text("Request Access", color = UnveilPrimaryNavy)
                }
            }
        }
    }
}
