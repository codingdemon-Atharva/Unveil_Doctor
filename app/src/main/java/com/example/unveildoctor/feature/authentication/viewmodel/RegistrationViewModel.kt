package com.example.unveildoctor.feature.authentication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.repository.DoctorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegistrationFormState(
    val step: Int = 1,
    // Step 1
    val fullName: String = "",
    val fullNameError: String? = null,
    val email: String = "",
    val emailError: String? = null,
    val mobileNumber: String = "",
    val mobileNumberError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmPassword: String = "",
    val confirmPasswordError: String? = null,

    // Step 2
    val medicalRegistrationNumber: String = "",
    val medicalRegistrationNumberError: String? = null,
    val qualification: String = "",
    val qualificationError: String? = null,
    val specialisation: String = "",
    val specialisationError: String? = null,
    val yearsOfExperience: String = "",
    val yearsOfExperienceError: String? = null,

    // Step 3
    val clinicName: String = "",
    val clinicNameError: String? = null,
    val clinicAddress: String = "",
    val clinicAddressError: String? = null,
    val city: String = "",
    val cityError: String? = null,
    val state: String = "",
    val stateError: String? = null,
    val consultationType: String = "Clinic",

    // Step 4
    val acceptTerms: Boolean = false,
    val acceptPrivacy: Boolean = false,
    val termsError: String? = null,

    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val generalError: String? = null
)

@HiltViewModel
class RegistrationViewModel @Inject constructor(
    private val doctorRepository: DoctorRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(RegistrationFormState())
    val formState: StateFlow<RegistrationFormState> = _formState.asStateFlow()

    fun updateField(update: (RegistrationFormState) -> RegistrationFormState) {
        _formState.update(update)
    }

    fun validateAndNext() {
        val current = _formState.value
        when (current.step) {
            1 -> {
                var valid = true
                val nameErr = if (current.fullName.isBlank()) "Name cannot be empty" else null
                val emailRegex = android.util.Patterns.EMAIL_ADDRESS
                val emailErr = when {
                    current.email.isBlank() -> "Email cannot be empty"
                    !emailRegex.matcher(current.email).matches() -> "Invalid email format"
                    else -> null
                }
                val mobileErr = when {
                    current.mobileNumber.isBlank() -> "Mobile number cannot be empty"
                    current.mobileNumber.length < 10 -> "Invalid mobile number format"
                    else -> null
                }
                val passErr = when {
                    current.password.length < 6 -> "Password must be at least 6 characters"
                    else -> null
                }
                val confirmErr = when {
                    current.confirmPassword != current.password -> "Passwords do not match"
                    else -> null
                }

                if (nameErr != null || emailErr != null || mobileErr != null || passErr != null || confirmErr != null) {
                    valid = false
                }

                _formState.update {
                    it.copy(
                        fullNameError = nameErr,
                        emailError = emailErr,
                        mobileNumberError = mobileErr,
                        passwordError = passErr,
                        confirmPasswordError = confirmErr
                    )
                }

                if (valid) {
                    _formState.update { it.copy(step = 2) }
                }
            }
            2 -> {
                var valid = true
                val regErr = if (current.medicalRegistrationNumber.isBlank()) "Registration number cannot be empty" else null
                val qualErr = if (current.qualification.isBlank()) "Qualification cannot be empty" else null
                val specErr = if (current.specialisation.isBlank()) "Specialisation cannot be empty" else null
                val expErr = if (current.yearsOfExperience.toIntOrNull() == null || current.yearsOfExperience.toInt() < 0) "Enter valid years of experience" else null

                if (regErr != null || qualErr != null || specErr != null || expErr != null) {
                    valid = false
                }

                _formState.update {
                    it.copy(
                        medicalRegistrationNumberError = regErr,
                        qualificationError = qualErr,
                        specialisationError = specErr,
                        yearsOfExperienceError = expErr
                    )
                }

                if (valid) {
                    _formState.update { it.copy(step = 3) }
                }
            }
            3 -> {
                var valid = true
                val clinicErr = if (current.clinicName.isBlank()) "Clinic name cannot be empty" else null
                val addrErr = if (current.clinicAddress.isBlank()) "Clinic address cannot be empty" else null
                val cityErr = if (current.city.isBlank()) "City cannot be empty" else null
                val stateErr = if (current.state.isBlank()) "State cannot be empty" else null

                if (clinicErr != null || addrErr != null || cityErr != null || stateErr != null) {
                    valid = false
                }

                _formState.update {
                    it.copy(
                        clinicNameError = clinicErr,
                        clinicAddressError = addrErr,
                        cityError = cityErr,
                        stateError = stateErr
                    )
                }

                if (valid) {
                    _formState.update { it.copy(step = 4) }
                }
            }
            4 -> {
                if (!current.acceptTerms || !current.acceptPrivacy) {
                    _formState.update { it.copy(termsError = "You must accept Terms and Privacy Policy") }
                    return
                }
                submitRegistration()
            }
        }
    }

    fun previousStep() {
        val current = _formState.value
        if (current.step > 1) {
            _formState.update { it.copy(step = it.step - 1) }
        }
    }

    private fun submitRegistration() {
        val current = _formState.value
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true, generalError = null) }
            val doctor = Doctor(
                fullName = current.fullName,
                email = current.email,
                mobileNumber = current.mobileNumber,
                medicalRegistrationNumber = current.medicalRegistrationNumber,
                qualification = current.qualification,
                specialisation = current.specialisation,
                yearsOfExperience = current.yearsOfExperience.toIntOrNull() ?: 0,
                clinicName = current.clinicName,
                clinicAddress = current.clinicAddress,
                city = current.city,
                state = current.state,
                consultationType = current.consultationType,
                verificationStatus = "PENDING"
            )
            val result = doctorRepository.registerDoctor(doctor, current.password)
            result.fold(
                onSuccess = {
                    _formState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { error ->
                    _formState.update { it.copy(isLoading = false, generalError = error.message ?: "Registration failed") }
                }
            )
        }
    }
}
