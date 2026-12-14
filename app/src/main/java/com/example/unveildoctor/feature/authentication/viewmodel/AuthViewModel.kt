package com.example.unveildoctor.feature.authentication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.Doctor
import com.example.unveildoctor.domain.repository.DoctorRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val currentDoctor: Doctor? = null,
    val error: String? = null,
    val isAuthenticated: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val doctorRepository: DoctorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            doctorRepository.observeCurrentDoctor().collect { doctor ->
                _uiState.update {
                    it.copy(
                        currentDoctor = doctor,
                        isAuthenticated = doctor != null
                    )
                }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = doctorRepository.loginDoctor(email, password)
            result.fold(
                onSuccess = { doctor ->
                    _uiState.update { it.copy(isLoading = false, currentDoctor = doctor, isAuthenticated = true) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message ?: "Login failed") }
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            doctorRepository.logout()
            _uiState.update { it.copy(currentDoctor = null, isAuthenticated = false) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
