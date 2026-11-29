package com.jarvis.ai.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class JarvisState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

/**
 * Native Compose Realistic Visualizer Orb (Arc Reactor).
 * Zero external libraries (Ponytail compliant).
 * Renders multi-ring quantum field reacting dynamically to microphone audio amplitude.
 */
@Composable
fun VisualizerOrb(
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    amplitude: Float = 0.0f, // 0.0f to 1.0f from mic or TTS
    state: JarvisState = JarvisState.IDLE
) {
    // State-driven color shifting
    val targetPrimaryColor = when (state) {
        JarvisState.IDLE -> CyberCyanPrimary
        JarvisState.LISTENING -> StatusListening
        JarvisState.THINKING -> StatusThinking
        JarvisState.SPEAKING -> CyberCyanPrimary
    }

    val targetSecondaryColor = when (state) {
        JarvisState.IDLE -> CyberCobaltSecondary
        JarvisState.LISTENING -> Color(0xFF00B0FF)
        JarvisState.THINKING -> CyberVioletAccent
        JarvisState.SPEAKING -> CyberVioletAccent
    }

    val primaryColor by animateColorAsState(
        targetValue = targetPrimaryColor,
        animationSpec = tween(durationMillis = 350),
        label = "OrbPrimaryColor"
    )

    val secondaryColor by animateColorAsState(
        targetValue = targetSecondaryColor,
        animationSpec = tween(durationMillis = 350),
        label = "OrbSecondaryColor"
    )

    // Smooth spring physics on amplitude
    val smoothAmplitude by animateFloatAsState(
        targetValue = amplitude.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "SmoothAmplitude"
    )

    // Idle rotation & breathing transitions
    val infiniteTransition = rememberInfiniteTransition(label = "OrbMotion")
    
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (state == JarvisState.THINKING) 3000 else 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "OrbRotation"
    )

    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreathingScale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = (size.minDimension / 2.6f) * breathingScale

            // 1. Core Ambient Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = 0.45f + (smoothAmplitude * 0.4f)),
                        secondaryColor.copy(alpha = 0.15f + (smoothAmplitude * 0.2f)),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * (1.2f + (smoothAmplitude * 0.5f))
                ),
                radius = baseRadius * 1.5f,
                center = center
            )

            // 2. Inner Pulsing Core
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f),
                        primaryColor.copy(alpha = 0.8f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseRadius * (0.35f + (smoothAmplitude * 0.3f))
                ),
                radius = baseRadius * (0.4f + (smoothAmplitude * 0.25f)),
                center = center
            )

            // 3. Fluid Outer Waveform Ring (24 radial wave nodes)
            val wavePath = Path()
            val points = 32
            val angleStep = (2 * PI / points).toFloat()
            val dynamicRadius = baseRadius * (1.0f + (smoothAmplitude * 0.35f))

            for (i in 0 until points) {
                val currentAngle = (i * angleStep) + Math.toRadians(rotationAngle.toDouble()).toFloat()
                // Modulate radial offset with mic frequency harmonics
                val harmonic = sin(i * 3.5 + rotationAngle * 0.05).toFloat() * (smoothAmplitude * 28f)
                val r = dynamicRadius + harmonic
                val x = center.x + r * cos(currentAngle)
                val y = center.y + r * sin(currentAngle)

                if (i == 0) {
                    wavePath.moveTo(x, y)
                } else {
                    wavePath.lineTo(x, y)
                }
            }
            wavePath.close()

            drawPath(
                path = wavePath,
                brush = Brush.sweepGradient(
                    colors = listOf(
                        primaryColor,
                        secondaryColor,
                        primaryColor.copy(alpha = 0.2f),
                        primaryColor
                    ),
                    center = center
                ),
                style = Stroke(
                    width = 3.5f + (smoothAmplitude * 5f),
                    cap = StrokeCap.Round
                )
            )

            // 4. Counter-rotating geometric tick segments
            val segmentCount = 12
            val tickRadius = baseRadius * 1.18f
            val tickLength = 12f + (smoothAmplitude * 16f)

            for (i in 0 until segmentCount) {
                val segAngle = Math.toRadians((i * (360.0 / segmentCount) - (rotationAngle * 0.85))).toFloat()
                val startX = center.x + tickRadius * cos(segAngle)
                val startY = center.y + tickRadius * sin(segAngle)
                val endX = center.x + (tickRadius + tickLength) * cos(segAngle)
                val endY = center.y + (tickRadius + tickLength) * sin(segAngle)

                drawLine(
                    color = primaryColor.copy(alpha = 0.65f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
