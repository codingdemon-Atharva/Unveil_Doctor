package com.example.unveildoctor.ui.patients

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.unveil.core.protocol.UnveilProtocolV2
import com.unveil.core.theme.QrCodeRenderer
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryOutlinedButton
import com.unveil.core.theme.SanctuaryPillBadge
import com.unveil.core.theme.SanctuaryPrimaryButton
import com.unveil.core.theme.SanctuaryTonalCard
import kotlinx.coroutines.delay
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Passive Clinic QR Receiver & BLE V2 Waiting Hub backed by BluetoothRepository.prepareClinicQrSession().
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDiscoveryScreen(
    onBack: () -> Unit,
    onNavigateToBriefViewer: () -> Unit,
    viewModel: PatientDiscoveryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val connectionState by viewModel.connectionState.collectAsState()
    val activeQr by viewModel.activeClinicQr.collectAsState()
    val trustMatchCode by viewModel.activeTrustMatchCode.collectAsState()

    var qrRefreshTick by remember { mutableIntStateOf(0) }
    var secondsRemaining by remember { mutableLongStateOf(60L) }
    var copiedPayload by remember { mutableStateOf(false) }

    val jsonCodec = remember { Json { encodeDefaults = true } }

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
            viewModel.startPassiveListening()
        }
    }

    LaunchedEffect(Unit) {
        if (hasPermissions) {
            viewModel.startPassiveListening()
        } else {
            viewModel.refreshClinicQrSession()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopPassiveListening()
        }
    }

    LaunchedEffect(qrRefreshTick) {
        secondsRemaining = 60L
        while (secondsRemaining > 0L) {
            delay(1_000L)
            secondsRemaining -= 1L
        }
        viewModel.refreshClinicQrSession()
        qrRefreshTick += 1
    }

    val clinicQrJson = remember(activeQr) {
        activeQr?.let { jsonCodec.encodeToString(it) } ?: ""
    }

    val qrBitmap = remember(clinicQrJson) {
        if (clinicQrJson.isBlank()) null else QrCodeRenderer.encodeToBitmap(clinicQrJson, sizePx = 560)
    }

    LaunchedEffect(connectionState) {
        if (connectionState is BluetoothConnectionState.TransferCompleted) {
            onNavigateToBriefViewer()
        }
    }

    Scaffold(
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Clinic QR · Passive Receiver",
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SanctuaryCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SanctuaryColors.MintWash,
                borderColor = SanctuaryColors.DoctorPineHeader.copy(alpha = 0.25f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, null, tint = SanctuaryColors.DoctorPineHeader)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            "100% Patient-Owned Push",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryColors.DoctorPineHeader
                        )
                        Text(
                            "Show this QR code to the patient. They choose what to mask and push directly to your desk. You cannot browse or pull their files.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryColors.EspressoInk
                        )
                    }
                }
            }

            if (!hasPermissions) {
                SanctuaryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SanctuaryColors.CaramelWash,
                    borderColor = SanctuaryColors.CaramelWarmth.copy(alpha = 0.4f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = SanctuaryColors.CaramelWarmth)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Bluetooth LE permissions required for clinic handshake",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryColors.EspressoInk
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    SanctuaryPrimaryButton(
                        text = "Grant BLE Permissions",
                        onClick = {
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
                        },
                        containerColor = SanctuaryColors.DoctorPineHeader,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            SanctuaryCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = SanctuaryColors.DoctorPineHeader.copy(alpha = 0.28f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Clinic Pairing QR",
                        style = MaterialTheme.typography.titleLarge,
                        color = SanctuaryColors.EspressoInk
                    )
                    SanctuaryPillBadge(
                        text = "Rotates in ${secondsRemaining}s",
                        containerColor = SanctuaryColors.CaramelWash,
                        contentColor = SanctuaryColors.CaramelWarmth
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (qrBitmap != null) {
                    SanctuaryTonalCard(
                        containerColor = SanctuaryColors.OatMilkWhite,
                        contentPadding = 16.dp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Clinic Pairing QR Code",
                            modifier = Modifier
                                .size(220.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    }
                }

                if (trustMatchCode != null) {
                    Spacer(Modifier.height(12.dp))
                    SanctuaryTonalCard(containerColor = SanctuaryColors.MintWash, contentPadding = 10.dp) {
                        Text(
                            "Verified 4-Digit Trust Code: #$trustMatchCode",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryColors.DoctorPineHeader,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "Wait passively until your patient scans this QR and taps 'Push Masked Brief'.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuaryColors.MochaMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SanctuaryOutlinedButton(
                        text = "Refresh QR",
                        onClick = {
                            viewModel.refreshClinicQrSession()
                            copiedPayload = false
                            qrRefreshTick += 1
                        },
                        icon = Icons.Default.Refresh,
                        accentColor = SanctuaryColors.DoctorPineHeader,
                        modifier = Modifier.weight(1f)
                    )
                    SanctuaryOutlinedButton(
                        text = if (copiedPayload) "QR Copied" else "Copy QR JSON",
                        onClick = {
                            if (clinicQrJson.isNotBlank()) {
                                clipboard.setText(AnnotatedString(clinicQrJson))
                                copiedPayload = true
                            }
                        },
                        icon = Icons.Default.ContentCopy,
                        accentColor = SanctuaryColors.DoctorPineHeader,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val connLabel = when (val state = connectionState) {
                is BluetoothConnectionState.Scanning -> "Listening for UNV2 patient beacons..."
                is BluetoothConnectionState.WaitingForPatient -> "GATT linked — awaiting biometric push"
                is BluetoothConnectionState.Authenticated -> "ECDH Trust Match verified (#${trustMatchCode ?: "----"})"
                is BluetoothConnectionState.Transferring -> "Receiving encrypted UNV2 chunks..."
                is BluetoothConnectionState.TransferCompleted -> "Briefing received cleanly!"
                is BluetoothConnectionState.Error -> state.message
                is BluetoothConnectionState.TransferFailed -> "Rejected: ${state.reason}"
                else -> "Standby · UUID ${UnveilProtocolV2.SERVICE_UUID_V2.toString().take(8)}"
            }

            SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Bluetooth, null, tint = SanctuaryColors.DoctorPineHeader)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "BLE V2 Ephemeral Receiver",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryColors.EspressoInk
                            )
                            Text(
                                connLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = SanctuaryColors.MochaMuted
                            )
                        }
                    }
                    SanctuaryPillBadge(
                        text = "Passive",
                        containerColor = SanctuaryColors.MintWash,
                        contentColor = SanctuaryColors.MatchaSage
                    )
                }

                Spacer(Modifier.height(14.dp))

                SanctuaryPrimaryButton(
                    text = "Open Ephemeral Brief Viewer",
                    onClick = onNavigateToBriefViewer,
                    icon = Icons.Default.Visibility,
                    containerColor = SanctuaryColors.DoctorPineHeader,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
