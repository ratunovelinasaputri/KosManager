package com.kosmanager.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFFF6F4EF)
val Ink = Color(0xFF1F2A37)
val Muted = Color(0xFF4B5563)
val Accent = Color(0xFF0F766E)
val Soft = Color(0xFFCCFBF1)
val SoftInk = Color(0xFF0F5E57)
val Warn = Color(0xFFB45309)
val WarnBg = Color(0xFFFEF3C7)
val WarnInk = Color(0xFF92400E)
val GrayBg = Color(0xFFE5E7EB)
val GrayInk = Color(0xFF374151)
val Line = Color(0xFFD1D5DB)
val Danger = Color(0xFFA32D2D)

@Composable
fun KosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            background = Bg,
            surface = Color.White,
            onSurface = Ink
        ),
        content = content
    )
}
