package com.example.wifianalyzer.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Blue700,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = Blue500,
    secondary = Green500,
    background = Grey50,
    surface = androidx.compose.ui.graphics.Color.White,
    onBackground = Grey900,
    onSurface = Grey900,
    surfaceVariant = Grey100,
    outline = Grey400,
    outlineVariant = Grey200
)

@Composable
fun WifiAnalyzerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
