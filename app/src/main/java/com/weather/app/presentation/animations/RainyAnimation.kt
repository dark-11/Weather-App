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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor
import kotlin.random.Random

private data class RainDrop(
    val xFraction: Float,
    val length: Float,
    val speed: Float,
    val phase: Float,
    val alpha: Float
)

private data class Ripple(
    val xFraction: Float,
    val phase: Float
)

/**
 * Falling rain streaks with subtle ripples along the bottom edge.
 */
@Composable
fun RainyAnimation(modifier: Modifier = Modifier, isDay: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "rainy")

    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing)
        ),
        label = "rainTime"
    )

    val rippleTime by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing)
        ),
        label = "rippleTime"
    )

    val drops = remember {
        List(90) {
            val r = Random(it)
            RainDrop(
                xFraction = r.nextFloat(),
                length = 12f + r.nextFloat() * 18f,
                speed = 0.7f + r.nextFloat() * 0.6f,
                phase = r.nextFloat(),
                alpha = 0.25f + r.nextFloat() * 0.35f
            )
        }
    }

    val ripples = remember {
        List(8) {
            val r = Random(it + 100)
            Ripple(xFraction = r.nextFloat(), phase = r.nextFloat())
        }
    }

    val rainColor = Color(0xFFCBD9E8)

    Canvas(modifier = modifier.fillMaxSize()) {
        // Falling streaks
        drops.forEach { drop ->
            val progress = (time * drop.speed + drop.phase) % 1f
            val x = drop.xFraction * size.width
            val y = progress * (size.height + drop.length) - drop.length
            drawLine(
                color = rainColor.copy(alpha = drop.alpha),
                start = Offset(x, y),
                end = Offset(x - drop.length * 0.18f, y + drop.length),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }

        // Bottom ripples
        ripples.forEach { ripple ->
            val progress = (rippleTime + ripple.phase) % 1f
            val x = ripple.xFraction * size.width
            val y = size.height * 0.94f
            val radius = progress * size.width * 0.06f
            val alpha = (1f - progress) * 0.4f
            drawCircle(
                color = rainColor.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )
        }
    }
}

@Preview(name = "Rainy - Day", widthDp = 360, heightDp = 640)
@Composable
private fun RainyAnimationDayPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.RAIN, isDay = true))) {
        RainyAnimation(isDay = true)
    }
}

@Preview(name = "Rainy - Night", widthDp = 360, heightDp = 640)
@Composable
private fun RainyAnimationNightPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.RAIN, isDay = false))) {
        RainyAnimation(isDay = false)
    }
}
