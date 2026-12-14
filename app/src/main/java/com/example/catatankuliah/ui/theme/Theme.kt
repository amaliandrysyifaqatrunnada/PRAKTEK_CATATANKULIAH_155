package com.example.catatankuliah.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = TelorAsinPrimary,
    onPrimary = Color.White,
    primaryContainer = TelorAsinContainer,
    onPrimaryContainer = TextDarkTeal,
    secondary = CyanAccent,
    onSecondary = Color.White,
    background = BackgroundTelorAsin,
    surface = SurfaceWhite,
    onBackground = TextDarkTeal,
    onSurface = TextDarkTeal
)

@Composable
fun CatatanKuliahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
