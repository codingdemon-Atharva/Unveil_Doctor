package com.example.unveildoctor.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryPillBadge
import com.unveil.core.theme.SanctuaryPrimaryButton

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SanctuaryColors.WarmCupCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SanctuaryPillBadge(
            text = "Zero-Retention Clinical Desk",
            containerColor = SanctuaryColors.MintWash,
            contentColor = SanctuaryColors.DoctorPineHeader,
            icon = Icons.Default.Shield
        )

        Spacer(Modifier.height(28.dp))

        SanctuaryCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = SanctuaryColors.DoctorPineHeader.copy(alpha = 0.25f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.LocalHospital,
                    contentDescription = null,
                    tint = SanctuaryColors.DoctorPineHeader,
                    modifier = Modifier.height(52.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Unveil Clinician Companion",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SanctuaryColors.EspressoInk,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Receive patient-pushed masked context via Clinic QR & encrypted BLE V2. Nothing stored permanently; every session wipes after consultation.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SanctuaryColors.MochaMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        SanctuaryPrimaryButton(
            text = "Enter Clinical Practice",
            onClick = onFinish,
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            containerColor = SanctuaryColors.DoctorPineHeader,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
