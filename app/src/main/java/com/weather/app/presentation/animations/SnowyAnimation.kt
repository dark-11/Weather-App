package com.weather.app.presentation.animations

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor
import kotlin.math.sin
import kotlin.random.Random

private data class Snowflake(
    val xFraction: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val swayAmplitude: Float,
    val swaySpeed: Float,
    val alpha: Float
)

/**
 * Gently drifting snowflakes with horizontal sway, evoking a frosted scene.
 */
@Composable
fun SnowyAnimation(modifier: Modifier = Modifier, isDay: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "snowy")

    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing)
        ),
        label = "snowTime"
    )

    val flakes = remember {
        List(60) {
            val r = Random(it)
            Snowflake(
                xFraction = r.nextFloat(),
                radius = 1.5f + r.nextFloat() * 3.5f,
                speed = 0.3f + r.nextFloat() * 0.7f,
                phase = r.nextFloat(),
                swayAmplitude = 0.01f + r.nextFloat() * 0.03f,
                swaySpeed = 1f + r.nextFloat() * 2f,
                alpha = 0.4f + r.nextFloat() * 0.5f
            )
        }
    }

    val snowColor = if (isDay) Color.White else Color(0xFFE8F0FA)

    Canvas(modifier = modifier.fillMaxSize()) {
        flakes.forEach { flake ->
            val progress = (time * flake.speed + flake.phase) % 1f
            val baseX = flake.xFraction * size.width
            val sway = sin((progress * 2 * Math.PI * flake.swaySpeed) + flake.phase * 10).toFloat()
            val x = baseX + sway * flake.swayAmplitude * size.width
            val y = progress * size.height
            drawCircle(
                color = snowColor.copy(alpha = flake.alpha),
                radius = flake.radius,
                center = Offset(x, y)
            )
        }
    }
}

@Preview(name = "Snowy - Day", widthDp = 360, heightDp = 640)
@Composable
private fun SnowyAnimationDayPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.SNOW, isDay = true))) {
        SnowyAnimation(isDay = true)
    }
}

@Preview(name = "Snowy - Night", widthDp = 360, heightDp = 640)
@Composable
private fun SnowyAnimationNightPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.SNOW, isDay = false))) {
        SnowyAnimation(isDay = false)
    }
}
