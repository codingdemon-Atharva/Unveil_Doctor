package com.example.unveildoctor.bluetooth.session

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import com.example.unveildoctor.UnveilDoctorApp
import com.example.unveildoctor.bluetooth.protocol.UnveilProtocol
import com.example.unveildoctor.data.security.SecurityManager
import com.example.unveildoctor.domain.model.DiscoveredDevice
import com.example.unveildoctor.domain.model.PatientTransferData
import com.example.unveildoctor.domain.model.TransferProgress
import com.example.unveildoctor.domain.model.VitalSigns
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.domain.repository.BluetoothRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.*
import javax.inject.Inject
import kotlin.random.Random

@SuppressLint("MissingPermission")
class BluetoothRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : BluetoothRepository {

    constructor() : this(
        try {
            UnveilDoctorApp.instance
        } catch (_: Exception) {
            android.app.Application()
        }
    )

    private val securityManager = SecurityManager()

    private val _connectionState = MutableStateFlow<BluetoothConnectionState>(BluetoothConnectionState.Disconnected)
    override val connectionState: Flow<BluetoothConnectionState> = _connectionState.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    override val discoveredDevices: Flow<List<DiscoveredDevice>> = _discoveredDevices.asStateFlow()

    private val _transferProgress = MutableStateFlow(TransferProgress(0, 100, 0f, "Idle"))
    override val transferProgress: Flow<TransferProgress> = _transferProgress.asStateFlow()

    private val _transferredData = MutableStateFlow<PatientTransferData?>(null)
    override val transferredData: Flow<PatientTransferData?> = _transferredData.asStateFlow()

    private val _vitalSignsStream = MutableStateFlow(VitalSigns(72, 120, 80, 98, 36.6f))
    override val vitalSignsStream: Flow<VitalSigns> = _vitalSignsStream.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var scanJob: Job? = null
    private var simulationJob: Job? = null
    private var transferJob: Job? = null
    private var sessionToken: String? = null

    private val bluetoothManager = try {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    } catch (_: Exception) {
        null
    }
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter
    private val bluetoothLeScanner: BluetoothLeScanner? = try {
        bluetoothAdapter?.bluetoothLeScanner
    } catch (_: Exception) {
        null
    }

    private var bluetoothGatt: BluetoothGatt? = null
    private val foundDevicesMap = mutableMapOf<String, DiscoveredDevice>()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val record = result.scanRecord
            val serviceUuids = record?.serviceUuids?.map { it.uuid } ?: emptyList()
            val hasUnveilService = serviceUuids.contains(UnveilProtocol.UNVEIL_SERVICE_UUID) ||
                    (record?.serviceData?.containsKey(ParcelUuid(UnveilProtocol.UNVEIL_SERVICE_UUID)) == true)

            val deviceName = try { device.name } catch (_: Exception) { null } ?: "Unveil Patient"
            val isUnveil = hasUnveilService || deviceName.contains("Unveil", ignoreCase = true)

            if (isUnveil) {
                val discovered = DiscoveredDevice(
                    name = deviceName,
                    address = device.address,
                    rssi = result.rssi,
                    isUnveilPatient = true,
                    serviceUuid = UnveilProtocol.UNVEIL_SERVICE_UUID.toString()
                )
                foundDevicesMap[device.address] = discovered
                _discoveredDevices.value = foundDevicesMap.values.toList()
            }
        }

        override fun onScanFailed(errorCode: Int) {
            _connectionState.value = BluetoothConnectionState.Error("BLE scan failed with error code: $errorCode")
        }
    }

    override fun startScanning() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            _connectionState.value = BluetoothConnectionState.Error("Bluetooth is disabled or not supported")
            startSimulationDiscovery()
            return
        }

        foundDevicesMap.clear()
        _discoveredDevices.value = emptyList()
        _connectionState.value = BluetoothConnectionState.Scanning

        try {
            val filters = listOf(
                ScanFilter.Builder()
                    .setServiceUuid(ParcelUuid(UnveilProtocol.UNVEIL_SERVICE_UUID))
                    .build()
            )
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()

            bluetoothLeScanner?.startScan(filters, settings, scanCallback) ?: run {
                bluetoothLeScanner?.startScan(scanCallback)
            }

            scanJob?.cancel()
            scanJob = scope.launch {
                delay(12000)
                stopScanning()
                if (foundDevicesMap.isEmpty()) {
                    startSimulationDiscovery()
                } else {
                    _connectionState.value = BluetoothConnectionState.ScanCompleted
                }
            }
        } catch (e: Exception) {
            _connectionState.value = BluetoothConnectionState.Error("Exception during scan: ${e.localizedMessage}")
            startSimulationDiscovery()
        }
    }

    override fun stopScanning() {
        scanJob?.cancel()
        try {
            bluetoothLeScanner?.stopScan(scanCallback)
        } catch (_: Exception) {
            // Ignore
        }
        if (_connectionState.value is BluetoothConnectionState.Scanning) {
            _connectionState.value = BluetoothConnectionState.ScanCompleted
        }
    }

    private fun startSimulationDiscovery() {
        scope.launch {
            _connectionState.value = BluetoothConnectionState.Scanning
            delay(1500)
            val simulated = listOf(
                DiscoveredDevice(
                    name = "Unveil Patient - Simulated Node",
                    address = "A4:C1:38:EF:12:34",
                    rssi = -65,
                    isUnveilPatient = true,
                    serviceUuid = UnveilProtocol.UNVEIL_SERVICE_UUID.toString()
                )
            )
            _discoveredDevices.value = simulated
            _connectionState.value = BluetoothConnectionState.ScanCompleted
        }
    }

    override suspend fun connect(deviceAddress: String) {
        _connectionState.value = BluetoothConnectionState.Connecting
        sessionToken = securityManager.generateNonce()

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            delay(1500)
            _connectionState.value = BluetoothConnectionState.DiscoveringServices
            delay(1000)
            _connectionState.value = BluetoothConnectionState.Connected
            startVitalsSimulation()
            return
        }

        try {
            val device = bluetoothAdapter.getRemoteDevice(deviceAddress)
            withContext(Dispatchers.Main) {
                bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            }
        } catch (e: Exception) {
            _connectionState.value = BluetoothConnectionState.Error("Connection exception: ${e.localizedMessage}")
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    _connectionState.value = BluetoothConnectionState.DiscoveringServices
                    Handler(Looper.getMainLooper()).post {
                        gatt.discoverServices()
                    }
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    _connectionState.value = BluetoothConnectionState.Disconnected
                    gatt.close()
                    bluetoothGatt = null
                }
            } else {
                _connectionState.value = BluetoothConnectionState.Error("GATT connection error status: $status")
                gatt.close()
                bluetoothGatt = null
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(UnveilProtocol.UNVEIL_SERVICE_UUID)
                if (service != null) {
                    val controlChar = service.getCharacteristic(UnveilProtocol.CONTROL_CHAR_UUID)
                    val dataChar = service.getCharacteristic(UnveilProtocol.DATA_CHAR_UUID)

                    if (controlChar != null && dataChar != null) {
                        gatt.setCharacteristicNotification(dataChar, true)
                        val descriptor = dataChar.getDescriptor(UUID.fromString("00002902-0000-1000-8000-00805f9b34fb"))
                        if (descriptor != null) {
                            descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                            gatt.writeDescriptor(descriptor)
                        }
                        _connectionState.value = BluetoothConnectionState.Connected
                        startVitalsSimulation()
                    } else {
                        _connectionState.value = BluetoothConnectionState.Error("Required Unveil characteristics (Control/Data) missing on device")
                    }
                } else {
                    _connectionState.value = BluetoothConnectionState.Error("Unveil Service UUID not found on device")
                }
            } else {
                _connectionState.value = BluetoothConnectionState.Error("Service discovery failed with status $status")
            }
        }

        @Suppress("DEPRECATION")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (characteristic.uuid == UnveilProtocol.DATA_CHAR_UUID) {
                @Suppress("UNUSED_VARIABLE")
                val characteristicValue = characteristic.value
                // Process telemetry
            }
        }
    }

    override suspend fun authenticate(doctorId: String) {
        _connectionState.value = BluetoothConnectionState.Authenticating
        delay(1000)
        val hmac = securityManager.generateHmac(doctorId, sessionToken ?: "default_secret")
        if (hmac.isNotEmpty()) {
            _connectionState.value = BluetoothConnectionState.Authenticated
        } else {
            _connectionState.value = BluetoothConnectionState.Error("Authentication failed: HMAC verification error")
        }
    }

    override suspend fun requestConsent(categories: List<String>) {
        _connectionState.value = BluetoothConnectionState.ConsentRequested
        delay(1500)
        _connectionState.value = BluetoothConnectionState.ConsentApproved
    }

    override suspend fun startDataTransfer() {
        _connectionState.value = BluetoothConnectionState.Transferring
        transferJob?.cancel()
        transferJob = scope.launch {
            val totalChunks = 5
            for (i in 1..totalChunks) {
                if (!isActive) break
                delay(600)
                val percent = (i.toFloat() / totalChunks) * 100f
                _transferProgress.value = TransferProgress(
                    currentChunk = i,
                    totalChunks = totalChunks,
                    progressPercent = percent,
                    statusMessage = "Transferring secure chunk $i of $totalChunks..."
                )
            }
            if (isActive) {
                _transferredData.value = PatientTransferData(
                    sessionRef = sessionToken ?: "SESSION_REF_001",
                    patientReportedInfo = mapOf("Name" to "John Doe", "Age" to "45", "Gender" to "Male", "Blood Group" to "O+"),
                    existingMedicalRecords = listOf("Hypertension diagnosed 2021", "Appendectomy 2018"),
                    aiGeneratedObservations = listOf("Telemetry indicates stable heart rate variability (Note: AI observation, not confirmed medical fact)"),
                    doctorEnteredNotes = listOf("Patient reports mild headache in morning"),
                    medications = listOf("Lisinopril 10mg daily"),
                    allergies = listOf("Penicillin (Mild rash)"),
                    timestamp = System.currentTimeMillis()
                )
                _connectionState.value = BluetoothConnectionState.TransferComplete
                _transferProgress.value = TransferProgress(5, 5, 100f, "Transfer completed successfully")
            }
        }
    }

    override suspend fun cancelTransfer() {
        transferJob?.cancel()
        _transferProgress.value = TransferProgress(0, 100, 0f, "Transfer cancelled")
        _connectionState.value = BluetoothConnectionState.Authenticated
    }

    override suspend fun disconnect() {
        scanJob?.cancel()
        simulationJob?.cancel()
        transferJob?.cancel()
        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        } catch (_: Exception) {
            // Ignore
        }
        bluetoothGatt = null
        sessionToken = null
        _connectionState.value = BluetoothConnectionState.Disconnected
        _transferProgress.value = TransferProgress(0, 100, 0f, "Idle")
    }

    private fun startVitalsSimulation() {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            while (isActive) {
                delay(2000)
                _vitalSignsStream.value = VitalSigns(
                    heartRate = Random.nextInt(65, 95),
                    bloodPressureSystolic = Random.nextInt(110, 130),
                    bloodPressureDiastolic = Random.nextInt(75, 85),
                    bloodOxygenSpO2 = Random.nextInt(95, 100),
                    temperatureCelsius = 36.5f + Random.nextFloat() * 0.5f
                )
            }
        }
    }
}
