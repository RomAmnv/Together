package com.ryadom.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF294D40)
val Paper = Color(0xFFF8F7F2)
val Muted = Color(0xFF7C867D)
val Sage = Color(0xFFE6EBD9)
val Coral = Color(0xFFEBA08D)
val Lilac = Color(0xFFB0AED7)

@Composable
fun RyadomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Ink, onPrimary = Color.White, background = Paper,
            surface = Paper, onSurface = Ink, secondary = Muted, surfaceVariant = Sage,
            error = Color(0xFFAA403A), outline = Color(0xFFD5DACF)),
        typography = Typography(), content = content
    )
}
