package com.example.ucp2pam_0180.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Hijau40,
    primaryContainer = HijauContainer,
    secondary = Coklat40,
    secondaryContainer = Coklat80,
    background = Krem,
    surface = Krem,
)

private val DarkColors = darkColorScheme(
    primary = Hijau80,
    secondary = Coklat80,
)

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
