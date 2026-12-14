package com.example.unveildoctor.ui.patients

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.unveildoctor.bluetooth.session.BluetoothRepositoryImpl
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientConnectionScreen(onBack: () -> Unit) {
    val bluetoothRepo = remember { BluetoothRepositoryImpl() }
    val connectionState by bluetoothRepo.connectionState.collectAsState(initial = BluetoothConnectionState.Disconnected)
    val coroutineScope = rememberCoroutineScope()

    var isConnected by remember { mutableStateOf(false) }

    LaunchedEffect(connectionState) {
        isConnected = connectionState is BluetoothConnectionState.Connected
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patient Connection & Sensor Pairing") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = UnveilSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Telemetry Device Connection",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = if (isConnected) "Status: Connected to Unveil Telemetry Sensor" else "Status: Disconnected",
                        color = if (isConnected) UnveilGreen else UnveilLightText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                if (isConnected) {
                                    bluetoothRepo.disconnect()
                                } else {
                                    bluetoothRepo.connect("AA:BB:CC:DD:EE:FF")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = UnveilCyan)
                    ) {
                        Text(if (isConnected) "Disconnect Device" else "Pair / Connect Sensor", color = UnveilPrimaryNavy)
                    }
                }
            }
        }
    }
}
