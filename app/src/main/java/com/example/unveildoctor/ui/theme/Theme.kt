package com.example.unveildoctor.ui.theme

import androidx.compose.runtime.Composable
import com.unveil.core.theme.UnveilSanctuaryTheme

@Composable
fun UnveilDoctorTheme(
    content: @Composable () -> Unit
) {
    UnveilSanctuaryTheme(
        isDoctorApp = true,
        content = content
    )
}
