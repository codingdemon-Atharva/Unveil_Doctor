package com.example.unveildoctor.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unveildoctor.domain.model.ConsentCategory
import com.example.unveildoctor.domain.repository.BluetoothConnectionState
import com.example.unveildoctor.domain.repository.BluetoothRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientConsentViewModel @Inject constructor(
    private val bluetoothRepository: BluetoothRepository
) : ViewModel() {

    val connectionState: StateFlow<BluetoothConnectionState> = bluetoothRepository.connectionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BluetoothConnectionState.Disconnected)

    fun requestConsent(selectedCategories: List<ConsentCategory>, onApproved: () -> Unit) {
        viewModelScope.launch {
            val categoryIds = selectedCategories.map { it.id }
            bluetoothRepository.requestConsent(categoryIds)
            onApproved()
        }
    }
}
