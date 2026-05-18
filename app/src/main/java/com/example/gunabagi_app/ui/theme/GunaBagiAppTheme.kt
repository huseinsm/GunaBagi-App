package com.example.gunabagi_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Skema warna standar jika aplikasi dibuka dalam mode Terang (Light Mode)
private val LightColorScheme = lightColorScheme()

// Skema warna standar jika aplikasi dibuka dalam mode Gelap (Dark Mode)
private val DarkColorScheme = darkColorScheme()

@Composable
fun GunaBagiAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}