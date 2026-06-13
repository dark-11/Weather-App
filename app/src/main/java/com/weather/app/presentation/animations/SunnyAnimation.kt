package com.weather.app.presentation.animations

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Animated sunny scene: a glowing sun with rotating rays and softly
 * floating light particles, drawn entirely with Canvas.
 */
@Composable
fun SunnyAnimation(modifier: Modifier = Modifier, isDay: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "sunny")

    val rayRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 40_000, easing = LinearEasing)
        ),
        label = "rayRotation"
    )

    val glowPulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val particleTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing)
        ),
        label = "particleTime"
    )

    val particles = remember {
        List(14) {
            Particle(
                seed = Random(it).nextFloat(),
                xFraction = Random(it * 31).nextFloat(),
                ySpeed = 0.3f + Random(it * 17).nextFloat() * 0.7f,
                radius = 1.5f + Random(it * 7).nextFloat() * 2.5f
            )
        }
    }

    val sunColor = if (isDay) Color(0xFFFFE08A) else Color(0xFFE8EEF7)
    val coreColor = if (isDay) Color(0xFFFFF6D6) else Color(0xFFF6F9FF)

    Canvas(modifier = modifier.fillMaxSize()) {
        val centerX = size.width * 0.78f
        val centerY = size.height * 0.18f
        val baseRadius = size.minDimension * 0.14f

        // Outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(sunColor.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(centerX, centerY),
                radius = baseRadius * 4f * glowPulse
            ),
            radius = baseRadius * 4f * glowPulse,
            center = Offset(centerX, centerY)
        )

        // Rotating rays
        withTransform({
            rotate(degrees = rayRotation, pivot = Offset(centerX, centerY))
        }) {
            val rayCount = 12
            repeat(rayCount) { i ->
                val angle = (360f / rayCount) * i
                val rad = Math.toRadians(angle.toDouble())
                val innerR = baseRadius * 1.3f
                val outerR = baseRadius * 2.0f
                val start = Offset(
                    x = centerX + (innerR * cos(rad)).toFloat(),
                    y = centerY + (innerR * sin(rad)).toFloat()
                )
                val end = Offset(
                    x = centerX + (outerR * cos(rad)).toFloat(),
                    y = centerY + (outerR * sin(rad)).toFloat()
                )
                drawLine(
                    color = sunColor.copy(alpha = 0.55f),
                    start = start,
                    end = end,
                    strokeWidth = baseRadius * 0.12f
                )
            }
        }

        // Sun core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor, sunColor),
                center = Offset(centerX, centerY),
                radius = baseRadius
            ),
            radius = baseRadius,
            center = Offset(centerX, centerY)
        )

        // Floating particles
        particles.forEach { p ->
            val progress = (particleTime + p.seed) % 1f
            val x = p.xFraction * size.width
            val y = size.height * (1f - progress)
            val sway = sin((progress * 2 * Math.PI * 2) + p.seed * 10).toFloat() * size.width * 0.03f
            val alpha = (sin(progress * Math.PI).toFloat()).coerceIn(0f, 1f) * 0.5f
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = p.radius,
                center = Offset(x + sway, y)
            )
        }
    }
}

internal data class Particle(
    val seed: Float,
    val xFraction: Float,
    val ySpeed: Float,
    val radius: Float
)

@Preview(name = "Sunny - Day", widthDp = 360, heightDp = 640)
@Composable
private fun SunnyAnimationDayPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.CLEAR, isDay = true))) {
        SunnyAnimation(isDay = true)
    }
}

@Preview(name = "Sunny - Night", widthDp = 360, heightDp = 640)
@Composable
private fun SunnyAnimationNightPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.CLEAR, isDay = false))) {
        SunnyAnimation(isDay = false)
    }
}
