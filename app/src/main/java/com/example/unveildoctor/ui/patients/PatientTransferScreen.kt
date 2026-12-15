package com.example.unveildoctor.ui.patients

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.unveil.core.protocol.UnveilProtocolV2
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryDivider
import com.unveil.core.theme.SanctuaryPillBadge
import com.unveil.core.theme.SanctuaryPrimaryButton
import com.unveil.core.theme.SanctuarySectionHeader
import com.unveil.core.theme.SanctuaryTonalCard
import com.unveil.core.theme.sanctuaryTextFieldColors
import kotlinx.coroutines.delay

/**
 * Masked Clinical Dossier Viewer (FLAG_SECURE protected in MainActivity).
 *
 * Displays only what the patient explicitly pushed via Patient-Owned Push, enforces a live
 * 15-minute ephemeral auto-wipe countdown, surfaces trauma-informed guidance prompts, and
 * lets the clinician push a compassionate two-way Take-Home Care & Counseling Plan back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientTransferScreen(
    onBack: () -> Unit,
    viewModel: PatientTransferViewModel = hiltViewModel()
) {
    val transferProgress by viewModel.transferProgress.collectAsState()
    val transferredData by viewModel.transferredData.collectAsState()
    val activeBriefing by viewModel.activeBriefing.collectAsState()
    val vaultRemainingSeconds by viewModel.remainingSeconds.collectAsState()
    val lastWipeReceipt by viewModel.lastWipeReceipt.collectAsState()
    val carePlanStatus by viewModel.carePlanStatus.collectAsState()

    var fallbackSeconds by remember {
        mutableLongStateOf(UnveilProtocolV2.DEFAULT_EPHEMERAL_TTL_MINUTES * 60L)
    }
    var sessionWipedManually by remember { mutableStateOf(false) }

    // Two-Way Take-Home Plan State
    var biologicalExplanation by remember { mutableStateOf("") }
    var counselingSuggestion by remember { mutableStateOf("") }
    var carePlanSent by remember { mutableStateOf(false) }

    LaunchedEffect(activeBriefing, sessionWipedManually) {
        if (sessionWipedManually || activeBriefing != null) return@LaunchedEffect
        while (fallbackSeconds > 0L) {
            delay(1_000L)
            fallbackSeconds -= 1L
        }
        viewModel.wipeEphemeralSession()
        sessionWipedManually = true
    }

    val effectiveRemaining = if (activeBriefing != null) vaultRemainingSeconds else fallbackSeconds
    val mins = effectiveRemaining / 60L
    val secs = effectiveRemaining % 60L
    val countdownFormatted = String.format("%02d:%02d", mins, secs)

    Scaffold(
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Masked Clinical Dossier",
                            color = SanctuaryColors.EspressoInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                        Text(
                            "FLAG_SECURE · RAM-Only Ephemeral View",
                            color = SanctuaryColors.MatchaSage,
                            fontSize = 11.sp
                        )
                    }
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
        if (sessionWipedManually) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SanctuaryColors.WarmCupCream)
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SanctuaryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SanctuaryColors.MintWash,
                    borderColor = SanctuaryColors.MatchaSage.copy(alpha = 0.35f)
                ) {
                    Icon(
                        Icons.Default.Shield,
                        null,
                        tint = SanctuaryColors.MatchaSage,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Ephemeral Dossier Cryptographically Wiped",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SanctuaryColors.EspressoInk
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (lastWipeReceipt != null) {
                            "All decrypted patient context, keys, and session buffers have been zeroized (${lastWipeReceipt!!.triggerReason}). Proof digest: ${lastWipeReceipt!!.proofDigestHex.take(18)}..."
                        } else {
                            "All decrypted patient context, keys, and session buffers have been zeroized. OP_EPHEMERAL_WIPED receipt ready for the patient's Black-Box Audit Trail."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryColors.MochaMuted
                    )
                    Spacer(Modifier.height(16.dp))
                    SanctuaryPrimaryButton(
                        text = "Return to Clinical Desk",
                        onClick = onBack,
                        containerColor = SanctuaryColors.DoctorPineHeader,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SanctuaryColors.WarmCupCream)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Ephemeral Auto-Wipe Countdown Banner
            item {
                Spacer(Modifier.height(4.dp))
                SanctuaryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SanctuaryColors.TerracottaWash,
                    borderColor = SanctuaryColors.TerracottaAlert.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Timer,
                                null,
                                tint = SanctuaryColors.TerracottaAlert,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    "Auto-Wipe Active",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SanctuaryColors.TerracottaAlert
                                )
                                Text(
                                    "Zero disk writes · FLAG_SECURE enforced",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuaryColors.EspressoInk
                                )
                            }
                        }
                        Surface(
                            color = SanctuaryColors.OatMilkWhite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SanctuaryColors.TerracottaAlert.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = countdownFormatted,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryColors.TerracottaAlert,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    SanctuaryPrimaryButton(
                        text = "End Appointment & Wipe Now",
                        onClick = {
                            viewModel.cancelTransfer()
                            sessionWipedManually = true
                        },
                        icon = Icons.Default.DeleteForever,
                        containerColor = SanctuaryColors.TerracottaAlert,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Live Transport Progress / Waiting State
            if (transferredData == null) {
                item {
                    SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                        SanctuarySectionHeader(
                            title = "Awaiting Patient Push",
                            subtitle = "Clinic desk is passively listening — zero doctor-pull requests",
                            trailing = {
                                SanctuaryPillBadge(
                                    text = "${transferProgress.progressPercent.toInt()}%",
                                    containerColor = SanctuaryColors.MintWash,
                                    contentColor = SanctuaryColors.DoctorPineHeader
                                )
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (transferProgress.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = SanctuaryColors.DoctorPineHeader,
                            trackColor = SanctuaryColors.SecondaryFoam
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Status: ${transferProgress.statusMessage}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryColors.MochaMuted
                        )
                    }
                }
            } else {
                val data = transferredData!!
                item {
                    SanctuaryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = SanctuaryColors.DoctorPineHeader.copy(alpha = 0.3f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = data.patientProfile["Name"] ?: "Protected Patient Alias",
                                style = MaterialTheme.typography.headlineMedium,
                                color = SanctuaryColors.EspressoInk
                            )
                            SanctuaryPillBadge(
                                text = "Ephemeral Packet",
                                containerColor = SanctuaryColors.MintWash,
                                contentColor = SanctuaryColors.MatchaSage,
                                icon = Icons.Default.Lock
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Session Reference: ${data.sessionRef}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryColors.MochaMuted
                        )
                        SanctuaryDivider(modifier = Modifier.padding(vertical = 10.dp))

                        if (data.medicalConditions.isNotEmpty()) {
                            CategorySectionCard("Presenting & Active Clinical Threads", data.medicalConditions)
                        }
                        if (data.aiGeneratedObservations.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            CategorySectionCard("Masked Personal & Contextual Summary", data.aiGeneratedObservations)
                        }
                    }
                }
            }

            // Trauma-Informed Clinician Prompts
            item {
                SanctuaryCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SanctuaryColors.CaramelWash,
                    borderColor = SanctuaryColors.CaramelWarmth.copy(alpha = 0.3f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, null, tint = SanctuaryColors.CaramelWarmth)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Trauma-Informed Clinician Prompts",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryColors.EspressoInk
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "• Begin by normalizing biological mind-body links before probing sensitive emotional history.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryColors.EspressoInk
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "• Reassure confidentiality and frame counseling referrals collaboratively.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryColors.EspressoInk
                    )
                }
            }

            // Two-Way Take-Home Plan Composer
            item {
                SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
                    SanctuarySectionHeader(
                        title = "Two-Way Take-Home Care Plan",
                        subtitle = "Encrypted summary sent directly back into patient's private vault"
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = biologicalExplanation,
                        onValueChange = { biologicalExplanation = it },
                        label = { Text("Biological Explanation (Plain Language)") },
                        placeholder = { Text("e.g. Hormonal shifts & chronic stress elevate cortisol...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.SecondaryFoam)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = counselingSuggestion,
                        onValueChange = { counselingSuggestion = it },
                        label = { Text("Supportive Counseling / Healing Note") },
                        placeholder = { Text("Gentle counseling referral without stigma...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.SecondaryFoam)
                    )
                    Spacer(Modifier.height(14.dp))
                    SanctuaryPrimaryButton(
                        text = if (carePlanSent) "Take-Home Plan Staged / Sent" else "Send Take-Home Plan to Patient",
                        onClick = {
                            viewModel.pushTakeHomePlan(
                                biologicalExplanation = biologicalExplanation,
                                recommendedFollowUp = "Follow up after next cycle / symptom review.",
                                counselingReferralNote = counselingSuggestion,
                                reassuranceNote = "Sharing sensitive history safely is valid and supported."
                            )
                            carePlanSent = true
                        },
                        icon = Icons.AutoMirrored.Filled.Send,
                        containerColor = SanctuaryColors.DoctorPineHeader,
                        enabled = biologicalExplanation.isNotBlank() || counselingSuggestion.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (carePlanStatus != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            carePlanStatus.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryColors.MatchaSage
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun CategorySectionCard(title: String, items: List<String>) {
    SanctuaryTonalCard(
        containerColor = SanctuaryColors.SecondaryFoam,
        contentPadding = 12.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            color = SanctuaryColors.DoctorPineHeader,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(6.dp))
        if (items.isEmpty()) {
            Text("None pushed for this session", color = SanctuaryColors.MochaMuted, style = MaterialTheme.typography.bodyMedium)
        } else {
            items.forEach { item ->
                Text(
                    text = "• $item",
                    color = SanctuaryColors.EspressoInk,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
