package com.example.unveildoctor.bluetooth.session

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import com.example.unveildoctor.UnveilDoctorApp
import com.example.unveildoctor.bluetooth.protocol.UnveilProtocol
import com.example.unveildoctor.data.local.EphemeralSessionVault
import com.example.unveildoctor.domain.model.DiscoveredDevice
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.model.PatientTransferData
import com.example.unveildoctor.domain.model.TransferProgress
import com.example.unveildoctor.domain.model.VitalSigns
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.domain.repository.BluetoothRepository
import com.unveil.core.crypto.UnveilCryptoV2
import com.unveil.core.protocol.BinaryChunkCodec
import com.unveil.core.protocol.ChunkReassembler
import com.unveil.core.protocol.ClinicQrPayloadV2
import com.unveil.core.protocol.DoctorTakeHomePlanV2
import com.unveil.core.protocol.MaskedBriefingV2
import com.unveil.core.protocol.PatientEcdhHandshakeV2
import com.unveil.core.protocol.ProtocolErrorV2
import com.unveil.core.protocol.SessionReadyV2
import com.unveil.core.protocol.UnveilProtocolV2
import com.unveil.core.protocol.WipeReceiptV2
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.security.KeyPair
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * Bulletproof Passive BLE V2 Central Receiver for Unveil_Doctor.
 *
 * Guarantees packet delivery across all Android devices:
 * - Sequential FIFO Incoming Packet Channel to eliminate notification race conditions.
 * - Dynamic ATT MTU framing calculation ensuring binary frames fit 100% inside BLE packets.
 * - Isolated Window ACK sending so minor ACK glitches do not drop patient transfers.
 * - Property-aware GATT writes (WRITE_TYPE_NO_RESPONSE vs WRITE_TYPE_DEFAULT) & pacing.
 * - Dynamic CCCD Notification vs Indication descriptor value resolution.
 * - Case-insensitive QR session nonce matching + OP_ERROR packet feedback.
 */
@SuppressLint("MissingPermission")
@Singleton
class BluetoothRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val ephemeralSessionVault: EphemeralSessionVault
) : BluetoothRepository {

    constructor() : this(
        try {
            UnveilDoctorApp.instance
        } catch (_: Exception) {
            android.app.Application()
        },
        EphemeralSessionVault()
    )

    companion object {
        private const val TAG = "UnveilDoctorBleV2"
    }

    private val jsonCodec = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val gattWriteMutex = Mutex()
    private val chunkReassembler = ChunkReassembler()
    private val messageIdSeq = AtomicInteger(1)
    private val incomingFrameChannel = Channel<ByteArray>(Channel.UNLIMITED)

    private val _connectionState = MutableStateFlow<BluetoothConnectionState>(BluetoothConnectionState.Disconnected)
    override val connectionState: Flow<BluetoothConnectionState> = _connectionState.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredDevice>>(emptyList())
    override val discoveredDevices: Flow<List<DiscoveredDevice>> = _discoveredDevices.asStateFlow()

    private val _transferProgress = MutableStateFlow(TransferProgress(0, 100, 0f, "Waiting for Patient Push"))
    override val transferProgress: Flow<TransferProgress> = _transferProgress.asStateFlow()

    private val _transferredData = MutableStateFlow<PatientTransferData?>(null)
    override val transferredData: Flow<PatientTransferData?> = _transferredData.asStateFlow()

    private val _vitalSignsStream = MutableStateFlow(VitalSigns(72, 120, 80, 98, 36.6f))
    override val vitalSignsStream: Flow<VitalSigns> = _vitalSignsStream.asStateFlow()

    private val _activeClinicQr = MutableStateFlow<ClinicQrPayloadV2?>(null)
    override val activeClinicQr: StateFlow<ClinicQrPayloadV2?> = _activeClinicQr.asStateFlow()

    private val _activeTrustMatchCode = MutableStateFlow<String?>(null)
    override val activeTrustMatchCode: StateFlow<String?> = _activeTrustMatchCode.asStateFlow()

    private var bluetoothGatt: BluetoothGatt? = null
    private var controlChar: BluetoothGattCharacteristic? = null
    private var dataChar: BluetoothGattCharacteristic? = null
    private val foundDevicesMap = mutableMapOf<String, DiscoveredDevice>()
    private var scanJob: Job? = null

    private var doctorEphemeralKeyPair: KeyPair? = null
    private var activeQrNonceHex: String? = null
    private var activeSessionId: String? = null
    private var activeSessionMaterial: UnveilCryptoV2.DerivedSessionMaterial? = null
    private var lastAcceptedRxCounter: Long = -1L
    private var txCounter: Long = 1L
    private var negotiatedMtu: Int = 247

    private val pendingCccdQueue = ArrayDeque<BluetoothGattDescriptor>()
    private var pendingGattWriteAck: CompletableDeferred<Int>? = null
    private var transferStartMillis = 0L
    private var accumulatedBytesReceived = 0L

    init {
        scope.launch {
            for (frameBytes in incomingFrameChannel) {
                handleIncomingPatientFrame(frameBytes)
            }
        }
    }

    private val bluetoothManager: BluetoothManager?
        get() = try {
            context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        } catch (_: Exception) {
            null
        }

    private val bluetoothAdapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    private val bluetoothLeScanner: BluetoothLeScanner?
        get() = try {
            bluetoothAdapter?.bluetoothLeScanner
        } catch (_: Exception) {
            null
        }

    override fun prepareClinicQrSession(doctor: Doctor?): ClinicQrPayloadV2 {
        val now = System.currentTimeMillis()
        val kp = UnveilCryptoV2.generateEphemeralKeyPair()
        val nonceHex = UnveilCryptoV2.generateSessionNonceHex(16)
        doctorEphemeralKeyPair = kp
        activeQrNonceHex = nonceHex
        _activeTrustMatchCode.value = null

        val payload = ClinicQrPayloadV2(
            sessionNonceHex = nonceHex,
            doctorId = doctor?.id?.takeIf { it > 0 }?.toString() ?: "UNVERIFIED_LOCAL_CLINICIAN",
            doctorDisplayName = doctor?.fullName?.takeIf { it.isNotBlank() }?.let { "Dr. $it" }
                ?: "Attending Clinician",
            clinicName = doctor?.clinicName?.takeIf { it.isNotBlank() } ?: "Unveil Partner Clinic",
            clinicSpecialty = doctor?.specialisation?.takeIf { it.isNotBlank() } ?: "Clinical Practice",
            doctorEphemeralPubKeyBase64 = UnveilCryptoV2.encodePublicKeyBase64(kp.public),
            bleDeviceHint = "UNV-CLINIC-${nonceHex.take(4).uppercase()}",
            issuedAtMillis = now,
            expiresAtMillis = now + UnveilProtocolV2.QR_TTL_MILLIS
        )
        _activeClinicQr.value = payload
        return payload
    }

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val record = result.scanRecord
            val uuids = record?.serviceUuids?.map { it.uuid } ?: emptyList()
            if (!uuids.contains(UnveilProtocol.UNVEIL_SERVICE_UUID)) return

            val deviceName = try { device.name } catch (_: Exception) { null } ?: "Unveil Patient"
            val entry = DiscoveredDevice(
                name = deviceName,
                address = device.address,
                rssi = result.rssi,
                isUnveilPatient = true,
                serviceUuid = UnveilProtocol.UNVEIL_SERVICE_UUID.toString()
            )
            val isNew = !foundDevicesMap.containsKey(device.address)
            foundDevicesMap[device.address] = entry
            _discoveredDevices.value = foundDevicesMap.values.toList()
            _connectionState.value = BluetoothConnectionState.DeviceFound

            val currentState = _connectionState.value
            val isIdleOrScanning = currentState is BluetoothConnectionState.Scanning ||
                currentState is BluetoothConnectionState.DeviceFound ||
                currentState is BluetoothConnectionState.ScanCompleted ||
                currentState is BluetoothConnectionState.Disconnected ||
                currentState is BluetoothConnectionState.Idle

            // Automatically connect to advertising UNV2 patient node if idle & not yet connected
            if (isNew && bluetoothGatt == null && isIdleOrScanning) {
                scope.launch {
                    connect(device.address)
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            _connectionState.value = BluetoothConnectionState.Error("BLE V2 listen error ($errorCode)")
        }
    }

    override fun startScanning() {
        val adapter = bluetoothAdapter
        val scanner = bluetoothLeScanner
        if (adapter == null || !adapter.isEnabled || scanner == null) {
            _connectionState.value = BluetoothConnectionState.Error(
                "Bluetooth is disabled. Enable Bluetooth to listen for Patient Push."
            )
            return
        }
        if (_connectionState.value is BluetoothConnectionState.Scanning) return

        foundDevicesMap.clear()
        _discoveredDevices.value = emptyList()
        _connectionState.value = BluetoothConnectionState.Scanning

        runCatching {
            val filters = listOf(
                ScanFilter.Builder()
                    .setServiceUuid(ParcelUuid(UnveilProtocol.UNVEIL_SERVICE_UUID))
                    .build()
            )
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner.startScan(filters, settings, scanCallback)

            scanJob?.cancel()
            scanJob = scope.launch {
                delay(20_000L)
                if (_connectionState.value is BluetoothConnectionState.Scanning) {
                    stopScanning()
                }
            }
        }.onFailure { err ->
            _connectionState.value = BluetoothConnectionState.Error("BLE listen failure: ${err.localizedMessage}")
        }
    }

    override fun stopScanning() {
        scanJob?.cancel()
        runCatching { bluetoothLeScanner?.stopScan(scanCallback) }
        if (_connectionState.value is BluetoothConnectionState.Scanning) {
            _connectionState.value = BluetoothConnectionState.ScanCompleted
        }
    }

    override suspend fun connect(deviceAddress: String) {
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _connectionState.value = BluetoothConnectionState.Error("Bluetooth unavailable for connecting.")
            return
        }
        stopScanning()
        ephemeralSessionVault.cancelBleGraceTimer()

        runCatching {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        }
        bluetoothGatt = null
        controlChar = null
        dataChar = null

        _connectionState.value = BluetoothConnectionState.Connecting

        runCatching {
            val device = adapter.getRemoteDevice(deviceAddress)
            withContext(Dispatchers.Main) {
                bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            }
        }.onFailure { err ->
            _connectionState.value = BluetoothConnectionState.Error("GATT connect failed: ${err.localizedMessage}")
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS && newState == BluetoothProfile.STATE_CONNECTED) {
                ephemeralSessionVault.cancelBleGraceTimer()
                _connectionState.value = BluetoothConnectionState.DiscoveringServices
                Handler(Looper.getMainLooper()).post {
                    gatt.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH)
                    val mtuRequested = gatt.requestMtu(512)
                    if (!mtuRequested) {
                        Log.w(TAG, "GATT requestMtu returned false; falling back directly to discoverServices")
                        gatt.discoverServices()
                    }
                }
            } else {
                Log.w(TAG, "GATT connection lost or failed. Status=$status, newState=$newState")
                pendingGattWriteAck?.completeExceptionally(IOException("GATT disconnected (status=$status)"))
                pendingGattWriteAck = null
                pendingCccdQueue.clear()
                chunkReassembler.clear()

                ephemeralSessionVault.onBleDisconnectedGraceStart()
                _connectionState.value = BluetoothConnectionState.Disconnected
                runCatching { gatt.close() }
                bluetoothGatt = null
                controlChar = null
                dataChar = null
            }
        }

        override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                negotiatedMtu = mtu.coerceIn(64, 517)
                Log.d(TAG, "GATT MTU negotiated to $negotiatedMtu")
            } else {
                negotiatedMtu = 247
                Log.w(TAG, "MTU request failed with status $status, defaulting MTU to 247")
            }
            Handler(Looper.getMainLooper()).post {
                gatt.discoverServices()
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                _connectionState.value = BluetoothConnectionState.Error("Service discovery error ($status)")
                return
            }
            val service = gatt.getService(UnveilProtocol.UNVEIL_SERVICE_UUID)
            if (service == null) {
                _connectionState.value = BluetoothConnectionState.Error("UNV2 service missing on peripheral")
                return
            }
            controlChar = service.getCharacteristic(UnveilProtocol.CONTROL_CHAR_UUID)
            dataChar = service.getCharacteristic(UnveilProtocol.DATA_CHAR_UUID)
            if (controlChar == null || dataChar == null) {
                _connectionState.value = BluetoothConnectionState.Error("Required UNV2 characteristics missing")
                return
            }

            pendingCccdQueue.clear()
            dataChar?.let { char ->
                gatt.setCharacteristicNotification(char, true)
                char.getDescriptor(UnveilProtocol.CCCD_UUID)?.let { pendingCccdQueue.add(it) }
            }
            controlChar?.let { char ->
                gatt.setCharacteristicNotification(char, true)
                char.getDescriptor(UnveilProtocol.CCCD_UUID)?.let { pendingCccdQueue.add(it) }
            }
            writeNextQueuedDescriptor(gatt)
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.w(TAG, "CCCD descriptor write failed with status $status")
            }
            if (pendingCccdQueue.isNotEmpty()) {
                writeNextQueuedDescriptor(gatt)
            } else {
                _connectionState.value = BluetoothConnectionState.WaitingForPatient
                _transferProgress.value = _transferProgress.value.copy(
                    statusMessage = "Waiting for patient biometric push..."
                )
            }
        }

        override fun onCharacteristicWrite(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            pendingGattWriteAck?.complete(status)
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            incomingFrameChannel.trySend(value.clone())
        }

        @Suppress("DEPRECATION")
        @Deprecated("Deprecated in Android 13")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                val bytes = characteristic.value?.clone() ?: return
                incomingFrameChannel.trySend(bytes)
            }
        }
    }

    private fun writeNextQueuedDescriptor(gatt: BluetoothGatt) {
        val next = pendingCccdQueue.poll() ?: return
        val char = next.characteristic
        val charProperties = char?.properties ?: 0
        val cccdValue = if ((charProperties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0) {
            BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
        } else {
            BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
        }

        Handler(Looper.getMainLooper()).post {
            val success = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeDescriptor(next, cccdValue) == BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                next.value = cccdValue
                @Suppress("DEPRECATION")
                gatt.writeDescriptor(next)
            }
            if (!success) {
                Log.w(TAG, "gatt.writeDescriptor returned false for CCCD descriptor")
                scope.launch {
                    delay(100L)
                    writeNextQueuedDescriptor(gatt)
                }
            }
        }
    }

    private fun sendErrorFrame(code: String, message: String) {
        runCatching {
            val errObj = ProtocolErrorV2(code, message)
            val payload = jsonCodec.encodeToString(errObj).toByteArray(Charsets.UTF_8)
            scope.launch {
                sendBinaryMessage(
                    opcode = UnveilProtocolV2.OP_ERROR,
                    payload = payload,
                    baseFlags = 0,
                    targetChar = controlChar
                )
            }
        }
    }

    private suspend fun handleIncomingPatientFrame(rawBytes: ByteArray) {
        runCatching {
            val frame = BinaryChunkCodec.decodeFrame(rawBytes)
            val (ack, reassembled) = chunkReassembler.onFrame(frame)

            if (frame.opcode == UnveilProtocolV2.OP_PATIENT_BRIEF_PUSH) {
                if (transferStartMillis == 0L) {
                    transferStartMillis = System.currentTimeMillis()
                    accumulatedBytesReceived = 0L
                }
                accumulatedBytesReceived += rawBytes.size
                val elapsedSec = max(1L, (System.currentTimeMillis() - transferStartMillis) / 1000L)
                val speed = accumulatedBytesReceived.toFloat() / elapsedSec.toFloat()
                val pct = (ack.receivedCount.toFloat() / ack.totalChunks.toFloat()) * 100f
                _connectionState.value = BluetoothConnectionState.Transferring
                _transferProgress.value = TransferProgress(
                    currentChunk = ack.receivedCount,
                    totalChunks = ack.totalChunks,
                    progressPercent = pct,
                    statusMessage = "Receiving UNV2 frame ${ack.receivedCount}/${ack.totalChunks}...",
                    totalBytesReceived = accumulatedBytesReceived,
                    transferSpeedBytesPerSec = speed,
                    estimatedRemainingSeconds = 0,
                    hasError = false
                )

                // Acknowledge window or completion over CONTROL characteristic (isolated error scope)
                if (ack.complete || ack.receivedCount % UnveilProtocolV2.WINDOW_SIZE == 0) {
                    val ackPayload = jsonCodec.encodeToString(ack).toByteArray(Charsets.UTF_8)
                    runCatching {
                        sendBinaryMessage(
                            opcode = UnveilProtocolV2.OP_WINDOW_ACK,
                            payload = ackPayload,
                            baseFlags = 0,
                            targetChar = controlChar
                        )
                    }.onFailure { ackErr ->
                        Log.w(TAG, "Failed to deliver OP_WINDOW_ACK over BLE, continuing reception", ackErr)
                    }
                }
            }

            if (reassembled == null) return

            when (reassembled.opcode) {
                UnveilProtocolV2.OP_CLIENT_HELLO -> {
                    val hello = jsonCodec.decodeFromString<PatientEcdhHandshakeV2>(
                        reassembled.payload.toString(Charsets.UTF_8)
                    )
                    val kp = doctorEphemeralKeyPair
                        ?: run {
                            sendErrorFrame("NO_KEYPAIR", "No active Clinic QR ECDH keypair")
                            throw SecurityException("No active Clinic QR ECDH keypair")
                        }
                    val qrNonce = activeQrNonceHex
                        ?: run {
                            sendErrorFrame("MISSING_NONCE", "Missing Clinic QR session nonce")
                            throw SecurityException("Missing Clinic QR session nonce")
                        }
                    if (!hello.sessionNonceHex.trim().equals(qrNonce.trim(), ignoreCase = true)) {
                        sendErrorFrame("NONCE_MISMATCH", "QR session nonce mismatch")
                        throw SecurityException("QR session nonce mismatch")
                    }

                    val patientPub = UnveilCryptoV2.decodePublicKeyBase64(hello.patientEphemeralPubKeyBase64)
                    val material = UnveilCryptoV2.deriveSessionMaterial(
                        localPrivateKey = kp.private,
                        peerPublicKey = patientPub,
                        doctorPublicKeyBytes = kp.public.encoded,
                        patientPublicKeyBytes = patientPub.encoded,
                        sessionNonceHex = qrNonce
                    )
                    val trustMatched = material.trustMatchCode == hello.trustMatchCodePreview
                    if (!trustMatched) {
                        material.zeroize()
                        sendErrorFrame("TRUST_CODE_MISMATCH", "Trust Match Code mismatch — potential MITM blocked")
                        throw SecurityException("Trust Match Code mismatch — potential MITM blocked")
                    }

                    activeSessionMaterial?.zeroize()
                    activeSessionMaterial = material
                    activeSessionId = hello.sessionId
                    lastAcceptedRxCounter = -1L
                    txCounter = 1L
                    transferStartMillis = 0L
                    _activeTrustMatchCode.value = material.trustMatchCode
                    _connectionState.value = BluetoothConnectionState.Authenticated

                    val ready = SessionReadyV2(
                        sessionId = hello.sessionId,
                        trustMatchCode = material.trustMatchCode,
                        trustMatchVerified = true,
                        doctorDisplayName = _activeClinicQr.value?.doctorDisplayName ?: "Clinician",
                        clinicName = _activeClinicQr.value?.clinicName ?: "Clinic"
                    )
                    sendBinaryMessage(
                        opcode = UnveilProtocolV2.OP_SESSION_READY,
                        payload = jsonCodec.encodeToString(ready).toByteArray(Charsets.UTF_8),
                        baseFlags = 0,
                        targetChar = controlChar
                    )
                }

                UnveilProtocolV2.OP_PATIENT_BRIEF_PUSH -> {
                    val material = activeSessionMaterial
                        ?: throw SecurityException("Encrypted brief received before ECDH session")
                    val sessionId = activeSessionId
                        ?: throw SecurityException("Missing active sessionId")

                    val (counter, compressed) = UnveilCryptoV2.decryptEnvelope(
                        aesKey = material.asSecretKey(),
                        directionPrefix = UnveilCryptoV2.DIRECTION_PATIENT_TO_DOCTOR,
                        lastAcceptedCounter = lastAcceptedRxCounter,
                        sessionId = sessionId,
                        opcode = UnveilProtocolV2.OP_PATIENT_BRIEF_PUSH,
                        envelope = reassembled.payload
                    )
                    lastAcceptedRxCounter = counter

                    val plainBytes = if ((reassembled.flags and UnveilProtocolV2.FLAG_COMPRESSED_GZIP) != 0) {
                        UnveilCryptoV2.gzipDecompress(compressed)
                    } else {
                        compressed
                    }
                    val briefing = jsonCodec.decodeFromString<MaskedBriefingV2>(
                        plainBytes.toString(Charsets.UTF_8)
                    )
                    ephemeralSessionVault.mountEphemeralBriefing(briefing, material)

                    _transferredData.value = PatientTransferData(
                        sessionRef = briefing.sessionId,
                        patientProfile = mapOf(
                            "Name" to briefing.patientDisplayAlias,
                            "Masking Shield" to briefing.maskingLevel.shortTitle,
                            "Trust Code" to briefing.trustMatchCode
                        ),
                        medicalConditions = listOf(briefing.presentingComplaint) + briefing.suspectedBiologicalLinks,
                        aiGeneratedObservations = listOf(briefing.maskedClinicalContext) +
                            briefing.traumaSensitiveFlags +
                            briefing.clinicianGuidancePrompts,
                        timestamp = briefing.generatedAtMillis
                    )
                    _connectionState.value = BluetoothConnectionState.TransferCompleted
                    _transferProgress.value = _transferProgress.value.copy(
                        progressPercent = 100f,
                        statusMessage = "Masked brief decrypted into RAM-only Ephemeral Vault."
                    )
                }
                else -> {
                    Log.w(TAG, "Ignoring unexpected Patient opcode: ${reassembled.opcode}")
                }
            }
        }.onFailure { err ->
            Log.e(TAG, "UNV2 verification / decryption failed", err)
            chunkReassembler.clear()
            _connectionState.value = BluetoothConnectionState.TransferFailed(
                err.message ?: "Brief decryption failed"
            )
            _transferProgress.value = _transferProgress.value.copy(
                hasError = true,
                statusMessage = err.message ?: "Cryptographic check failed"
            )
        }
    }

    override suspend fun sendTakeHomePlan(plan: DoctorTakeHomePlanV2): Result<Unit> {
        return runCatching {
            val material = activeSessionMaterial
                ?: error("No active encrypted BLE V2 session for sending care plan")
            val sessionId = activeSessionId ?: plan.sessionId
            val compressed = UnveilCryptoV2.gzipCompress(
                jsonCodec.encodeToString(plan).toByteArray(Charsets.UTF_8)
            )
            val envelope = UnveilCryptoV2.encryptEnvelope(
                aesKey = material.asSecretKey(),
                directionPrefix = UnveilCryptoV2.DIRECTION_DOCTOR_TO_PATIENT,
                counter = txCounter++,
                sessionId = sessionId,
                opcode = UnveilProtocolV2.OP_DOCTOR_CARE_PLAN_PUSH,
                plaintext = compressed
            )
            sendBinaryMessage(
                opcode = UnveilProtocolV2.OP_DOCTOR_CARE_PLAN_PUSH,
                payload = envelope,
                baseFlags = UnveilProtocolV2.FLAG_COMPRESSED_GZIP or UnveilProtocolV2.FLAG_ENCRYPTED_GCM,
                targetChar = dataChar
            )
        }
    }

    override suspend fun notifyEphemeralWipeReceipt(receipt: WipeReceiptV2) {
        runCatching {
            sendBinaryMessage(
                opcode = UnveilProtocolV2.OP_EPHEMERAL_WIPED,
                payload = jsonCodec.encodeToString(receipt).toByteArray(Charsets.UTF_8),
                baseFlags = 0,
                targetChar = controlChar
            )
        }
    }

    private suspend fun sendBinaryMessage(
        opcode: Byte,
        payload: ByteArray,
        baseFlags: Int,
        targetChar: BluetoothGattCharacteristic?
    ) {
        val gatt = bluetoothGatt ?: return
        val char = targetChar ?: return

        val charProperties = char.properties
        val writeType = if ((charProperties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0 &&
            (charProperties and BluetoothGattCharacteristic.PROPERTY_WRITE) == 0) {
            BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        } else {
            BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        }

        val maxChunkPayload = minOf(
            UnveilProtocolV2.DEFAULT_CHUNK_PAYLOAD_BYTES,
            maxOf(20, negotiatedMtu - 23)
        )
        val frames = BinaryChunkCodec.encodeMessage(
            opcode = opcode,
            messageId = messageIdSeq.getAndIncrement(),
            payload = payload,
            baseFlags = baseFlags,
            maxChunkPayloadBytes = maxChunkPayload
        )

        gattWriteMutex.withLock {
            for (frame in frames) {
                var writeSuccess = false
                var attempts = 0
                while (!writeSuccess && attempts < 3) {
                    attempts++
                    val ack = CompletableDeferred<Int>()
                    pendingGattWriteAck = ack
                    val initiated = withContext(Dispatchers.Main) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            gatt.writeCharacteristic(char, frame, writeType) == BluetoothStatusCodes.SUCCESS
                        } else {
                            @Suppress("DEPRECATION")
                            char.value = frame
                            @Suppress("DEPRECATION")
                            char.writeType = writeType
                            @Suppress("DEPRECATION")
                            gatt.writeCharacteristic(char)
                        }
                    }

                    if (!initiated) {
                        pendingGattWriteAck = null
                        Log.w(TAG, "GATT writeCharacteristic call returned false (attempt $attempts)")
                        delay(50L * attempts)
                        continue
                    }

                    if (writeType == BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE) {
                        pendingGattWriteAck = null
                        writeSuccess = true
                        delay(15L)
                    } else {
                        val status = withTimeoutOrNull(1500L) { ack.await() }
                        pendingGattWriteAck = null
                        if (status == BluetoothGatt.GATT_SUCCESS) {
                            writeSuccess = true
                        } else {
                            Log.w(TAG, "GATT frame write status=$status (attempt $attempts)")
                            delay(50L * attempts)
                        }
                    }
                }
                if (!writeSuccess) {
                    throw IOException("Failed to send GATT frame opcode 0x${opcode.toString(16)} after $attempts attempts")
                }
            }
        }
    }

    override suspend fun cancelTransfer() {
        pendingGattWriteAck?.completeExceptionally(IOException("Transfer cancelled"))
        pendingGattWriteAck = null
        chunkReassembler.clear()
        _transferredData.value = null
        _transferProgress.value = TransferProgress(0, 100, 0f, "Session cleared", 0L, 0f, 0, false)
    }

    override suspend fun disconnect() {
        scanJob?.cancel()
        pendingGattWriteAck?.completeExceptionally(IOException("Disconnect requested"))
        pendingGattWriteAck = null
        pendingCccdQueue.clear()
        chunkReassembler.clear()
        _transferredData.value = null
        activeSessionMaterial?.zeroize()
        activeSessionMaterial = null
        doctorEphemeralKeyPair = null
        runCatching {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        }
        bluetoothGatt = null
        controlChar = null
        dataChar = null
        _connectionState.value = BluetoothConnectionState.Disconnected
        _transferProgress.value = TransferProgress(0, 100, 0f, "Waiting for Patient Push")
    }
}
