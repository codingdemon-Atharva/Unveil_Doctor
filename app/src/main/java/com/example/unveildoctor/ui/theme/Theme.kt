package com.example.unveildoctor.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = UnveilCyan,
    secondary = UnveilGreen,
    background = UnveilNavyBackground,
    surface = UnveilSurface,
    onPrimary = UnveilPrimaryNavy,
    onSecondary = UnveilPrimaryNavy,
    onBackground = UnveilLightText,
    onSurface = UnveilLightText,
    error = UnveilError
)

private val LightColorScheme = lightColorScheme(
    primary = UnveilCyan,
    secondary = UnveilGreen,
    background = UnveilNavyBackground,
    surface = UnveilSurface,
    onPrimary = UnveilPrimaryNavy,
    onSecondary = UnveilPrimaryNavy,
    onBackground = UnveilLightText,
    onSurface = UnveilLightText,
    error = UnveilError
)

@Composable
fun UnveilDoctorTheme(
    darkTheme: Boolean = true, // Default to dark theme for Unveil healthcare design language
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
