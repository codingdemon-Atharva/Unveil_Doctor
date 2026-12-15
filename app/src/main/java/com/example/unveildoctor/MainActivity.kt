package com.example.unveildoctor

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.unveildoctor.feature.authentication.ui.AuthChoiceScreen
import com.example.unveildoctor.feature.authentication.ui.LoginScreen
import com.example.unveildoctor.feature.authentication.ui.RegistrationScreen
import com.example.unveildoctor.feature.authentication.viewmodel.AuthViewModel
import com.example.unveildoctor.feature.authentication.viewmodel.RegistrationViewModel
import com.example.unveildoctor.ui.consultation.ConsultationScreen
import com.example.unveildoctor.ui.dashboard.DashboardScreen
import com.example.unveildoctor.ui.onboarding.OnboardingScreen
import com.example.unveildoctor.ui.patients.PatientDiscoveryScreen
import com.example.unveildoctor.ui.patients.PatientTransferScreen
import com.example.unveildoctor.ui.patients.PatientsScreen
import com.example.unveildoctor.ui.profile.ProfileScreen
import com.example.unveildoctor.ui.theme.UnveilDoctorTheme
import com.unveil.core.theme.SanctuaryColors
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            UnveilDoctorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = SanctuaryColors.WarmCupCream
                ) {
                    val authViewModel: AuthViewModel = hiltViewModel()
                    val authState by authViewModel.uiState.collectAsState()

                    var currentScreen by remember { mutableStateOf("onboarding") }

                    LaunchedEffect(authState.isAuthenticated) {
                        if (authState.isAuthenticated &&
                            (currentScreen == "onboarding" ||
                                currentScreen == "auth_choice" ||
                                currentScreen == "login" ||
                                currentScreen == "register")
                        ) {
                            currentScreen = "dashboard"
                        }
                    }

                    // Enforce FLAG_SECURE whenever ephemeral masked briefing dossier is displayed
                    DisposableEffect(currentScreen) {
                        if (currentScreen == "patient_transfer") {
                            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                        onDispose {
                            if (currentScreen == "patient_transfer") {
                                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                            }
                        }
                    }

                    BackHandler(enabled = currentScreen != "onboarding" && currentScreen != "dashboard" && currentScreen != "auth_choice") {
                        currentScreen = when (currentScreen) {
                            "login", "register" -> "auth_choice"
                            else -> "dashboard"
                        }
                    }

                    when (currentScreen) {
                        "onboarding" -> OnboardingScreen(
                            onFinish = {
                                currentScreen = if (authState.isAuthenticated) "dashboard" else "auth_choice"
                            }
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
                            onNavigateToBriefViewer = { currentScreen = "patient_transfer" }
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
