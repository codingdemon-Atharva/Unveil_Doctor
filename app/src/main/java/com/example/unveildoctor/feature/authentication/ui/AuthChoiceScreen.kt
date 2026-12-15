package com.example.unveildoctor.feature.authentication.ui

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
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.SanctuaryOutlinedButton
import com.unveil.core.theme.SanctuaryPillBadge
import com.unveil.core.theme.SanctuaryPrimaryButton

@Composable
fun AuthChoiceScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SanctuaryColors.WarmCupCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SanctuaryPillBadge(
            text = "Verified Clinician Access",
            containerColor = SanctuaryColors.MintWash,
            contentColor = SanctuaryColors.DoctorPineHeader,
            icon = Icons.Default.VerifiedUser
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "UNVEIL DOCTOR",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            color = SanctuaryColors.DoctorPineHeader
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Trauma-informed ephemeral patient briefing receiver",
            style = MaterialTheme.typography.bodyLarge,
            color = SanctuaryColors.MochaMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(42.dp))
        SanctuaryPrimaryButton(
            text = "Sign In to Clinic Desk",
            onClick = onNavigateToLogin,
            containerColor = SanctuaryColors.DoctorPineHeader,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        SanctuaryOutlinedButton(
            text = "Register New Practitioner Account",
            onClick = onNavigateToRegister,
            accentColor = SanctuaryColors.DoctorPineHeader,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
