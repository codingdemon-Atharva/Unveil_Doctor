package com.example.unveildoctor.feature.profile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.repository.DoctorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val doctor: Doctor? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val doctorRepository: DoctorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            doctorRepository.observeCurrentDoctor().collect { doctor ->
                _uiState.update { it.copy(doctor = doctor) }
            }
        }
    }

    fun updateProfile(doctor: Doctor) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = doctorRepository.updateProfile(doctor)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            doctorRepository.logout()
        }
    }
}
