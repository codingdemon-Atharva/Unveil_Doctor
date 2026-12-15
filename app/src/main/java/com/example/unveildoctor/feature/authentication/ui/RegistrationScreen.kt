package com.example.unveildoctor.feature.authentication.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unveildoctor.feature.authentication.viewmodel.RegistrationFormState
import com.example.unveildoctor.feature.authentication.viewmodel.RegistrationViewModel
import com.unveil.core.theme.SanctuaryCard
import com.unveil.core.theme.SanctuaryColors
import com.unveil.core.theme.sanctuaryTextFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel,
    onRegistrationComplete: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.formState.collectAsState()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onRegistrationComplete()
        }
    }

    Scaffold(
        containerColor = SanctuaryColors.WarmCupCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Doctor Registration · Step ${state.step}/4",
                        color = SanctuaryColors.EspressoInk,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (state.step > 1) viewModel.previousStep() else onBack()
                    }) {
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LinearProgressIndicator(
                progress = { state.step / 4f },
                modifier = Modifier.fillMaxWidth(),
                color = SanctuaryColors.DoctorPineHeader,
                trackColor = SanctuaryColors.ParchmentBorder
            )

            when (state.step) {
                1 -> PersonalInfoStep(state, viewModel)
                2 -> ProfessionalInfoStep(state, viewModel)
                3 -> PracticeInfoStep(state, viewModel)
                4 -> ReviewAndSubmitStep(state, viewModel)
            }

            if (state.generalError != null) {
                Text(text = state.generalError!!, color = SanctuaryColors.TerracottaAlert)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.step > 1) {
                    OutlinedButton(
                        onClick = { viewModel.previousStep() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SanctuaryColors.DoctorPineHeader)
                    ) {
                        Text("Previous")
                    }
                }
                Button(
                    onClick = { viewModel.validateAndNext() },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    enabled = !state.isLoading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryColors.DoctorPineHeader,
                        contentColor = Color.White
                    )
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White)
                    } else {
                        Text(if (state.step == 4) "Submit Registration" else "Save & Continue", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalInfoStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Personal Information", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SanctuaryColors.DoctorPineHeader)

    OutlinedTextField(
        value = state.fullName,
        onValueChange = { value: String -> viewModel.updateField { it.copy(fullName = value, fullNameError = null) } },
        label = { Text("Full Name") },
        isError = state.fullNameError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.fullNameError != null) Text(state.fullNameError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.email,
        onValueChange = { value: String -> viewModel.updateField { it.copy(email = value, emailError = null) } },
        label = { Text("Email Address") },
        isError = state.emailError != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.emailError != null) Text(state.emailError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.mobileNumber,
        onValueChange = { value: String -> viewModel.updateField { it.copy(mobileNumber = value, mobileNumberError = null) } },
        label = { Text("Mobile Number") },
        isError = state.mobileNumberError != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.mobileNumberError != null) Text(state.mobileNumberError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.password,
        onValueChange = { value: String -> viewModel.updateField { it.copy(password = value, passwordError = null) } },
        label = { Text("Password (min 6 chars)") },
        isError = state.passwordError != null,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.passwordError != null) Text(state.passwordError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.confirmPassword,
        onValueChange = { value: String -> viewModel.updateField { it.copy(confirmPassword = value, confirmPasswordError = null) } },
        label = { Text("Confirm Password") },
        isError = state.confirmPasswordError != null,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.confirmPasswordError != null) Text(state.confirmPasswordError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun ProfessionalInfoStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Professional Information", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SanctuaryColors.DoctorPineHeader)

    OutlinedTextField(
        value = state.medicalRegistrationNumber,
        onValueChange = { value: String -> viewModel.updateField { it.copy(medicalRegistrationNumber = value, medicalRegistrationNumberError = null) } },
        label = { Text("Medical Registration Number") },
        isError = state.medicalRegistrationNumberError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.medicalRegistrationNumberError != null) Text(state.medicalRegistrationNumberError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.qualification,
        onValueChange = { value: String -> viewModel.updateField { it.copy(qualification = value, qualificationError = null) } },
        label = { Text("Qualification (e.g., MBBS, MD)") },
        isError = state.qualificationError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.qualificationError != null) Text(state.qualificationError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.specialisation,
        onValueChange = { value: String -> viewModel.updateField { it.copy(specialisation = value, specialisationError = null) } },
        label = { Text("Specialisation (e.g., Gynecology, Medicine)") },
        isError = state.specialisationError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.specialisationError != null) Text(state.specialisationError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.yearsOfExperience,
        onValueChange = { value: String -> viewModel.updateField { it.copy(yearsOfExperience = value, yearsOfExperienceError = null) } },
        label = { Text("Years of Experience") },
        isError = state.yearsOfExperienceError != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.yearsOfExperienceError != null) Text(state.yearsOfExperienceError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun PracticeInfoStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Practice Information", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SanctuaryColors.DoctorPineHeader)

    OutlinedTextField(
        value = state.clinicName,
        onValueChange = { value: String -> viewModel.updateField { it.copy(clinicName = value, clinicNameError = null) } },
        label = { Text("Clinic / Hospital Name") },
        isError = state.clinicNameError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.clinicNameError != null) Text(state.clinicNameError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.clinicAddress,
        onValueChange = { value: String -> viewModel.updateField { it.copy(clinicAddress = value, clinicAddressError = null) } },
        label = { Text("Clinic Address") },
        isError = state.clinicAddressError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.clinicAddressError != null) Text(state.clinicAddressError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.city,
        onValueChange = { value: String -> viewModel.updateField { it.copy(city = value, cityError = null) } },
        label = { Text("City") },
        isError = state.cityError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.cityError != null) Text(state.cityError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.state,
        onValueChange = { value: String -> viewModel.updateField { it.copy(state = value, stateError = null) } },
        label = { Text("State") },
        isError = state.stateError != null,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = sanctuaryTextFieldColors(SanctuaryColors.DoctorPineHeader, SanctuaryColors.OatMilkWhite)
    )
    if (state.stateError != null) Text(state.stateError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)

    Spacer(modifier = Modifier.height(8.dp))
    Text("Consultation Type:", fontWeight = FontWeight.Bold, color = SanctuaryColors.EspressoInk)
    val options = listOf("Independent Practice", "Clinic", "Hospital", "Other")
    options.forEach { type ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            RadioButton(
                selected = state.consultationType == type,
                onClick = { viewModel.updateField { it.copy(consultationType = type) } },
                colors = RadioButtonDefaults.colors(selectedColor = SanctuaryColors.DoctorPineHeader)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(type, color = SanctuaryColors.EspressoInk)
        }
    }
}

@Composable
fun ReviewAndSubmitStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Review & Submit", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SanctuaryColors.DoctorPineHeader)

    SanctuaryCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Full Name: ${state.fullName}", fontWeight = FontWeight.Bold, color = SanctuaryColors.EspressoInk)
            Text("Email: ${state.email}", color = SanctuaryColors.MochaMuted)
            Text("Mobile: ${state.mobileNumber}", color = SanctuaryColors.MochaMuted)
            Text("Registration No: ${state.medicalRegistrationNumber}", color = SanctuaryColors.MochaMuted)
            Text("Qualification: ${state.qualification}", color = SanctuaryColors.MochaMuted)
            Text("Specialisation: ${state.specialisation}", color = SanctuaryColors.MochaMuted)
            Text("Experience: ${state.yearsOfExperience} years", color = SanctuaryColors.MochaMuted)
            Text("Clinic: ${state.clinicName}, ${state.city}, ${state.state}", color = SanctuaryColors.MochaMuted)
            Text("Type: ${state.consultationType}", color = SanctuaryColors.EspressoInk, fontWeight = FontWeight.Medium)
        }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = state.acceptTerms,
            onCheckedChange = { checked: Boolean -> viewModel.updateField { it.copy(acceptTerms = checked, termsError = null) } },
            colors = CheckboxDefaults.colors(checkedColor = SanctuaryColors.DoctorPineHeader)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("I accept Terms and Zero-Retention Confidentiality Policy", color = SanctuaryColors.EspressoInk)
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = state.acceptPrivacy,
            onCheckedChange = { checked: Boolean -> viewModel.updateField { it.copy(acceptPrivacy = checked, termsError = null) } },
            colors = CheckboxDefaults.colors(checkedColor = SanctuaryColors.DoctorPineHeader)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("I accept Privacy & Ephemeral Wipe Guarantees", color = SanctuaryColors.EspressoInk)
    }

    if (state.termsError != null) {
        Text(state.termsError!!, color = SanctuaryColors.TerracottaAlert, style = MaterialTheme.typography.bodySmall)
    }
}
