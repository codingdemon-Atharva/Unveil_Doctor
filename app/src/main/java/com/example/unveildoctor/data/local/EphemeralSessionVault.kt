package com.example.unveildoctor.data.local

import com.unveil.core.crypto.UnveilCryptoV2
import com.unveil.core.protocol.MaskedBriefingV2
import com.unveil.core.protocol.UnveilProtocolV2
import com.unveil.core.protocol.WipeReceiptV2
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Strictly RAM-only Ephemeral Session Vault for Unveil_Doctor.
 *
 * Guarantees:
 * - Zero disk/Room/SharedPreferences persistence of decrypted patient briefings.
 * - Enforces 3 automatic self-destruct triggers:
 *   1. Manual clinician wipe ("End Appointment & Wipe")
 *   2. Consultation TTL countdown expiration (default 15 minutes)
 *   3. BLE disconnect grace timeout (30 seconds) or background shutdown
 * - Emits cryptographic WipeReceiptV2 for OP_EPHEMERAL_WIPED delivery.
 */
@Singleton
class EphemeralSessionVault @Inject constructor() {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var ttlJob: Job? = null
    private var bleGraceJob: Job? = null
    private var activeSessionMaterial: UnveilCryptoV2.DerivedSessionMaterial? = null

    private val _activeBriefing = MutableStateFlow<MaskedBriefingV2?>(null)
    val activeBriefing: StateFlow<MaskedBriefingV2?> = _activeBriefing.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private val _lastWipeReceipt = MutableStateFlow<WipeReceiptV2?>(null)
    val lastWipeReceipt: StateFlow<WipeReceiptV2?> = _lastWipeReceipt.asStateFlow()

    @Synchronized
    fun mountEphemeralBriefing(
        briefing: MaskedBriefingV2,
        sessionMaterial: UnveilCryptoV2.DerivedSessionMaterial? = null
    ) {
        ttlJob?.cancel()
        bleGraceJob?.cancel()
        activeSessionMaterial?.zeroize()

        activeSessionMaterial = sessionMaterial
        _lastWipeReceipt.value = null
        _activeBriefing.value = briefing

        val totalSecs = (briefing.ephemeralTtlMinutes.coerceIn(1, 60)) * 60L
        _remainingSeconds.value = totalSecs

        ttlJob = scope.launch {
            var remaining = totalSecs
            while (remaining > 0L && _activeBriefing.value != null) {
                delay(1_000L)
                remaining -= 1L
                _remainingSeconds.value = remaining
            }
            if (_activeBriefing.value != null) {
                wipeNow(TRIGGER_TTL_EXPIRED)
            }
        }
    }

    @Synchronized
    fun onBleDisconnectedGraceStart(graceMillis: Long = UnveilProtocolV2.BLE_DISCONNECT_GRACE_MILLIS) {
        if (_activeBriefing.value == null) return
        bleGraceJob?.cancel()
        bleGraceJob = scope.launch {
            delay(graceMillis)
            if (_activeBriefing.value != null) {
                wipeNow(TRIGGER_BLE_DISCONNECT_GRACE_EXPIRED)
            }
        }
    }

    @Synchronized
    fun cancelBleGraceTimer() {
        bleGraceJob?.cancel()
        bleGraceJob = null
    }

    @Synchronized
    fun wipeNow(triggerReason: String = TRIGGER_MANUAL): WipeReceiptV2? {
        ttlJob?.cancel()
        ttlJob = null
        bleGraceJob?.cancel()
        bleGraceJob = null

        val sessionId = _activeBriefing.value?.sessionId ?: "NO_ACTIVE_SESSION"
        _activeBriefing.value = null
        _remainingSeconds.value = 0L

        activeSessionMaterial?.zeroize()
        activeSessionMaterial = null

        val wipedAt = System.currentTimeMillis()
        val proof = UnveilCryptoV2.sha256Hex("WIPED:$sessionId:$wipedAt:$triggerReason")
        val receipt = WipeReceiptV2(
            sessionId = sessionId,
            wipedAtMillis = wipedAt,
            triggerReason = triggerReason,
            proofDigestHex = proof
        )
        _lastWipeReceipt.value = receipt
        return receipt
    }

    companion object {
        const val TRIGGER_MANUAL = "CLINICIAN_MANUAL_WIPE"
        const val TRIGGER_TTL_EXPIRED = "TTL_COUNTDOWN_EXPIRED"
        const val TRIGGER_BLE_DISCONNECT_GRACE_EXPIRED = "BLE_DISCONNECT_GRACE_EXPIRED"
        const val TRIGGER_APP_BACKGROUND = "APP_BACKGROUND_CLEANUP"
    }
}
