package com.example.unveildoctor.feature.authentication.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.unveildoctor.feature.authentication.viewmodel.RegistrationFormState
import com.example.unveildoctor.feature.authentication.viewmodel.RegistrationViewModel
import com.example.unveildoctor.ui.theme.UnveilCyan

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
        topBar = {
            TopAppBar(
                title = { Text("Doctor Registration - Step ${state.step} of 4") },
                navigationIcon = {
                    TextButton(onClick = {
                        if (state.step > 1) viewModel.previousStep() else onBack()
                    }) {
                        Text(if (state.step > 1) "Back" else "Cancel")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LinearProgressIndicator(
                progress = { state.step / 4f },
                modifier = Modifier.fillMaxWidth(),
                color = UnveilCyan
            )

            when (state.step) {
                1 -> PersonalInfoStep(state, viewModel)
                2 -> ProfessionalInfoStep(state, viewModel)
                3 -> PracticeInfoStep(state, viewModel)
                4 -> ReviewAndSubmitStep(state, viewModel)
            }

            if (state.generalError != null) {
                Text(text = state.generalError!!, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (state.step > 1) {
                    OutlinedButton(
                        onClick = { viewModel.previousStep() },
                        modifier = Modifier.fillMaxWidth(0.48f)
                    ) {
                        Text("Previous")
                    }
                }
                Button(
                    onClick = { viewModel.validateAndNext() },
                    modifier = Modifier.fillMaxWidth(if (state.step > 1) 0.95f else 1f),
                    enabled = !state.isLoading
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(if (state.step == 4) "Submit Registration" else "Save & Continue")
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalInfoStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Personal Information", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = UnveilCyan)

    OutlinedTextField(
        value = state.fullName,
        onValueChange = { value: String -> viewModel.updateField { it.copy(fullName = value, fullNameError = null) } },
        label = { Text("Full Name") },
        isError = state.fullNameError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.fullNameError != null) Text(state.fullNameError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.email,
        onValueChange = { value: String -> viewModel.updateField { it.copy(email = value, emailError = null) } },
        label = { Text("Email Address") },
        isError = state.emailError != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth()
    )
    if (state.emailError != null) Text(state.emailError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.mobileNumber,
        onValueChange = { value: String -> viewModel.updateField { it.copy(mobileNumber = value, mobileNumberError = null) } },
        label = { Text("Mobile Number") },
        isError = state.mobileNumberError != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth()
    )
    if (state.mobileNumberError != null) Text(state.mobileNumberError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.password,
        onValueChange = { value: String -> viewModel.updateField { it.copy(password = value, passwordError = null) } },
        label = { Text("Password (min 6 chars)") },
        isError = state.passwordError != null,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth()
    )
    if (state.passwordError != null) Text(state.passwordError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.confirmPassword,
        onValueChange = { value: String -> viewModel.updateField { it.copy(confirmPassword = value, confirmPasswordError = null) } },
        label = { Text("Confirm Password") },
        isError = state.confirmPasswordError != null,
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth()
    )
    if (state.confirmPasswordError != null) Text(state.confirmPasswordError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun ProfessionalInfoStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Professional Information", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = UnveilCyan)

    OutlinedTextField(
        value = state.medicalRegistrationNumber,
        onValueChange = { value: String -> viewModel.updateField { it.copy(medicalRegistrationNumber = value, medicalRegistrationNumberError = null) } },
        label = { Text("Medical Registration Number") },
        isError = state.medicalRegistrationNumberError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.medicalRegistrationNumberError != null) Text(state.medicalRegistrationNumberError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.qualification,
        onValueChange = { value: String -> viewModel.updateField { it.copy(qualification = value, qualificationError = null) } },
        label = { Text("Qualification (e.g., MBBS, MD)") },
        isError = state.qualificationError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.qualificationError != null) Text(state.qualificationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.specialisation,
        onValueChange = { value: String -> viewModel.updateField { it.copy(specialisation = value, specialisationError = null) } },
        label = { Text("Specialisation (e.g., Cardiology)") },
        isError = state.specialisationError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.specialisationError != null) Text(state.specialisationError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.yearsOfExperience,
        onValueChange = { value: String -> viewModel.updateField { it.copy(yearsOfExperience = value, yearsOfExperienceError = null) } },
        label = { Text("Years of Experience") },
        isError = state.yearsOfExperienceError != null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
    if (state.yearsOfExperienceError != null) Text(state.yearsOfExperienceError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
fun PracticeInfoStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Practice Information", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = UnveilCyan)

    OutlinedTextField(
        value = state.clinicName,
        onValueChange = { value: String -> viewModel.updateField { it.copy(clinicName = value, clinicNameError = null) } },
        label = { Text("Clinic / Hospital Name") },
        isError = state.clinicNameError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.clinicNameError != null) Text(state.clinicNameError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.clinicAddress,
        onValueChange = { value: String -> viewModel.updateField { it.copy(clinicAddress = value, clinicAddressError = null) } },
        label = { Text("Clinic Address") },
        isError = state.clinicAddressError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.clinicAddressError != null) Text(state.clinicAddressError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.city,
        onValueChange = { value: String -> viewModel.updateField { it.copy(city = value, cityError = null) } },
        label = { Text("City") },
        isError = state.cityError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.cityError != null) Text(state.cityError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    OutlinedTextField(
        value = state.state,
        onValueChange = { value: String -> viewModel.updateField { it.copy(state = value, stateError = null) } },
        label = { Text("State") },
        isError = state.stateError != null,
        modifier = Modifier.fillMaxWidth()
    )
    if (state.stateError != null) Text(state.stateError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

    Spacer(modifier = Modifier.height(8.dp))
    Text("Consultation Type:", fontWeight = FontWeight.Bold)
    val options = listOf("Independent Practice", "Clinic", "Hospital", "Other")
    options.forEach { type ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            RadioButton(
                selected = state.consultationType == type,
                onClick = { viewModel.updateField { it.copy(consultationType = type) } }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(type)
        }
    }
}

@Composable
fun ReviewAndSubmitStep(state: RegistrationFormState, viewModel: RegistrationViewModel) {
    Text("Review & Submit", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = UnveilCyan)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Full Name: ${state.fullName}", fontWeight = FontWeight.Bold)
            Text("Email: ${state.email}")
            Text("Mobile: ${state.mobileNumber}")
            Text("Registration No: ${state.medicalRegistrationNumber}")
            Text("Qualification: ${state.qualification}")
            Text("Specialisation: ${state.specialisation}")
            Text("Experience: ${state.yearsOfExperience} years")
            Text("Clinic: ${state.clinicName}, ${state.city}, ${state.state}")
            Text("Type: ${state.consultationType}")
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = state.acceptTerms,
            onCheckedChange = { checked: Boolean -> viewModel.updateField { it.copy(acceptTerms = checked, termsError = null) } }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("I accept Terms and Conditions")
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = state.acceptPrivacy,
            onCheckedChange = { checked: Boolean -> viewModel.updateField { it.copy(acceptPrivacy = checked, termsError = null) } }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("I accept Privacy Policy")
    }

    if (state.termsError != null) {
        Text(state.termsError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}
