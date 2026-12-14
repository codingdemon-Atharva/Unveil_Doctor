package com.example.unveildoctor.ui.patients

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.model.DiscoveredDevice
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDiscoveryScreen(
    onBack: () -> Unit,
    onNavigateToConsent: () -> Unit,
    viewModel: PatientDiscoveryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val connectionState by viewModel.connectionState.collectAsState()
    val discoveredDevices by viewModel.discoveredDevices.collectAsState()

    var hasPermissions by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            } else {
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermissions = permissions.values.all { it }
        if (hasPermissions) {
            viewModel.startScanning()
        }
    }

    LaunchedEffect(Unit) {
        if (hasPermissions) {
            viewModel.startScanning()
        } else {
            val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                )
            } else {
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.BLUETOOTH,
                    Manifest.permission.BLUETOOTH_ADMIN
                )
            }
            permissionLauncher.launch(permissionsToRequest)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopScanning()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bluetooth Patient Discovery", color = Color.White) },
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
            // Permission warning if denied
            if (!hasPermissions) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF332b00))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFFB300))
                            Text("Bluetooth Permissions Required", fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))
                        }
                        Text("Unveil Doctor requires Bluetooth permissions to scan and connect to nearby Unveil Patient devices.", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
                                } else {
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
                                }
                                permissionLauncher.launch(permissionsToRequest)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = UnveilCyan)
                        ) {
                            Text("Grant Permissions", color = UnveilPrimaryNavy)
                        }
                    }
                }
            }

            // Status Header Card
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
                    when (val state = connectionState) {
                        is BluetoothConnectionState.Scanning -> {
                            CircularProgressIndicator(color = UnveilCyan, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Scanning for Unveil Patients...", fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Looking for official BLE service UUID", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                            }
                        }
                        is BluetoothConnectionState.Connecting, is BluetoothConnectionState.DiscoveringServices, is BluetoothConnectionState.Authenticating -> {
                            CircularProgressIndicator(color = UnveilGreen, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Connecting & Discovering Services...", fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Establishing secure GATT connection", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                            }
                        }
                        is BluetoothConnectionState.Connected, is BluetoothConnectionState.Authenticated -> {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = UnveilGreen, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Device Connected & Authenticated", fontWeight = FontWeight.Bold, color = UnveilGreen)
                                Text("Ready for patient consent request", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                            }
                        }
                        is BluetoothConnectionState.Error -> {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Connection / Scan Error", fontWeight = FontWeight.Bold, color = Color.Red)
                                Text(state.message, style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                            }
                        }
                        else -> {
                            Icon(Icons.Default.Bluetooth, contentDescription = null, tint = UnveilCyan, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Scan Complete / Idle", fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Tap a verified patient device below to connect", style = MaterialTheme.typography.bodySmall, color = UnveilLightText)
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { if (hasPermissions) viewModel.startScanning() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = UnveilCyan)
                ) {
                    Icon(Icons.Default.BluetoothSearching, contentDescription = null, tint = UnveilPrimaryNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Scan", color = UnveilPrimaryNavy)
                }
                OutlinedButton(
                    onClick = { viewModel.stopScanning() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = UnveilCyan)
                ) {
                    Text("Stop Scan")
                }
            }

            Text(
                text = "Nearby Verified Patient Devices (${discoveredDevices.size})",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )

            // Device List
            if (discoveredDevices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (connectionState is BluetoothConnectionState.Scanning) "Searching for nearby Unveil Patient devices..." else "No Unveil Patient devices found. Tap 'Start Scan'.",
                        color = UnveilLightText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(discoveredDevices) { device ->
                        DeviceCard(device = device, onSelect = {
                            viewModel.selectDevice(device) {
                                onNavigateToConsent()
                            }
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceCard(device: DiscoveredDevice, onSelect: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = device.isUnveilPatient, onClick = onSelect),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = device.name,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    color = if (device.isUnveilPatient) UnveilGreen.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (device.isUnveilPatient) "Verified Unveil" else "Unknown Device",
                        color = if (device.isUnveilPatient) UnveilGreen else Color.Red,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(text = "MAC Address: ${device.address}", color = UnveilLightText, style = MaterialTheme.typography.bodySmall)
            Text(text = "Signal RSSI: ${device.rssi} dBm", color = UnveilLightText, style = MaterialTheme.typography.bodySmall)
            if (device.serviceUuid != null) {
                Text(text = "Service UUID: ${device.serviceUuid}", color = UnveilCyan, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
