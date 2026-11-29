package com.jarvis.ai.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// =========================================================================
// Cyber-HUD Arc Reactor Color Palette (OLED Optimized)
// =========================================================================

val CyberDarkBg = Color(0xFF040711)
val CyberSurface = Color(0xFF0A0F1D)
val CyberSurfaceVariant = Color(0xFF11182B)
val CyberBorderMuted = Color(0xFF1E2942)

val CyberCyanPrimary = Color(0xFF00E5FF)
val CyberCobaltSecondary = Color(0xFF0077FE)
val CyberVioletAccent = Color(0xFF7C4DFF)

val StatusListening = Color(0xFF00E676)
val StatusThinking = Color(0xFFFFB300)
val StatusSpeaking = Color(0xFF00E5FF)
val StatusError = Color(0xFFFF3D71)

val TextPrimary = Color(0xFFE2E8F0)
val TextSecondary = Color(0xFF94A3B8)
val TextTertiary = Color(0xFF64748B)

val CyberHudColorScheme: ColorScheme = darkColorScheme(
    primary = CyberCyanPrimary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF00363D),
    onPrimaryContainer = CyberCyanPrimary,
    secondary = CyberCobaltSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF00224D),
    onSecondaryContainer = Color(0xFF82B1FF),
    tertiary = CyberVioletAccent,
    onTertiary = Color.White,
    background = CyberDarkBg,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CyberBorderMuted,
    error = StatusError,
    onError = Color.White
)

/**
 * High-performance frosted glassmorphism container.
 * Uses zero third-party libraries; relies purely on native graphicsLayer.
 */
fun Modifier.cyberGlass(
    cornerRadius: Dp = 16.dp,
    borderAlpha: Float = 0.35f,
    surfaceAlpha: Float = 0.85f
): Modifier = this
    .graphicsLayer {
        alpha = 0.99f
        shape = RoundedCornerShape(cornerRadius)
        clip = true
    }
    .background(
        color = CyberSurface.copy(alpha = surfaceAlpha),
        shape = RoundedCornerShape(cornerRadius)
    )
    .border(
        BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    CyberCyanPrimary.copy(alpha = borderAlpha),
                    CyberVioletAccent.copy(alpha = borderAlpha * 0.4f),
                    Color.Transparent
                )
            )
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

@Composable
fun CyberHudTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberHudColorScheme,
        content = content
    )
}
