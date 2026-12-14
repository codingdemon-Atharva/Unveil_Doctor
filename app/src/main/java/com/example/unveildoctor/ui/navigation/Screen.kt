package com.example.unveildoctor.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object Patients : Screen("patients")
    object Consultation : Screen("consultation")
    object Profile : Screen("profile")
}
