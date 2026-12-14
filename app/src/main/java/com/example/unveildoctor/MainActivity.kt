package com.example.unveildoctor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.feature.authentication.ui.AuthChoiceScreen
import com.example.unveildoctor.feature.authentication.ui.LoginScreen
import com.example.unveildoctor.feature.authentication.ui.RegistrationScreen
import com.example.unveildoctor.feature.authentication.viewmodel.AuthViewModel
import com.example.unveildoctor.feature.authentication.viewmodel.RegistrationViewModel
import com.example.unveildoctor.ui.consultation.ConsultationScreen
import com.example.unveildoctor.ui.dashboard.DashboardScreen
import com.example.unveildoctor.ui.onboarding.OnboardingScreen
import com.example.unveildoctor.ui.patients.PatientConsentScreen
import com.example.unveildoctor.ui.patients.PatientDiscoveryScreen
import com.example.unveildoctor.ui.patients.PatientTransferScreen
import com.example.unveildoctor.ui.patients.PatientsScreen
import com.example.unveildoctor.ui.profile.ProfileScreen
import com.example.unveildoctor.ui.theme.UnveilDoctorTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnveilDoctorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val authViewModel: AuthViewModel = hiltViewModel()
                    val authState by authViewModel.uiState.collectAsState()

                    var currentScreen by remember { mutableStateOf("onboarding") }

                    LaunchedEffect(authState.isAuthenticated) {
                        if (authState.isAuthenticated && (currentScreen == "onboarding" || currentScreen == "auth_choice" || currentScreen == "login" || currentScreen == "register")) {
                            currentScreen = "dashboard"
                        }
                    }

                    when (currentScreen) {
                        "onboarding" -> OnboardingScreen(
                            onFinish = { currentScreen = if (authState.isAuthenticated) "dashboard" else "auth_choice" }
                        )
                        "auth_choice" -> AuthChoiceScreen(
                            onNavigateToLogin = { currentScreen = "login" },
                            onNavigateToRegister = { currentScreen = "register" }
                        )
                        "login" -> LoginScreen(
                            authViewModel = authViewModel,
                            onLoginSuccess = { currentScreen = "dashboard" },
                            onNavigateToRegister = { currentScreen = "register" },
                            onBack = { currentScreen = "auth_choice" }
                        )
                        "register" -> {
                            val registrationViewModel: RegistrationViewModel = hiltViewModel()
                            RegistrationScreen(
                                viewModel = registrationViewModel,
                                onRegistrationComplete = { currentScreen = "dashboard" },
                                onBack = { currentScreen = "auth_choice" }
                            )
                        }
                        "dashboard" -> DashboardScreen(
                            onNavigateToPatients = { currentScreen = "patients" },
                            onNavigateToConsultation = { currentScreen = "consultation" },
                            onNavigateToPatientConnection = { currentScreen = "patient_connection" },
                            onNavigateToProfile = { currentScreen = "profile" },
                            onNavigateToSettings = { currentScreen = "profile" }
                        )
                        "patients" -> PatientsScreen(
                            onBack = { currentScreen = "dashboard" }
                        )
                        "patient_connection" -> PatientDiscoveryScreen(
                            onBack = { currentScreen = "dashboard" },
                            onNavigateToConsent = { currentScreen = "patient_consent" }
                        )
                        "patient_consent" -> PatientConsentScreen(
                            onBack = { currentScreen = "patient_connection" },
                            onNavigateToTransfer = { currentScreen = "patient_transfer" }
                        )
                        "patient_transfer" -> PatientTransferScreen(
                            onBack = { currentScreen = "dashboard" }
                        )
                        "consultation" -> ConsultationScreen(
                            onBack = { currentScreen = "dashboard" }
                        )
                        "profile" -> ProfileScreen(
                            onBack = { currentScreen = "dashboard" },
                            onLogout = {
                                authViewModel.logout()
                                currentScreen = "auth_choice"
                            }
                        )
                    }
                }
            }
        }
    }
}
