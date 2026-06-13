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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val phase: Float,
    val twinkleSpeed: Float
)

/**
 * A field of gently twinkling stars for night-time backgrounds. Intended
 * to be layered behind the condition-specific animation (e.g. clouds/rain).
 */
@Composable
fun StarsAnimation(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "stars")
    val time by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkleTime"
    )

    val stars = remember {
        List(140) {
            val r = Random(it + 500)
            Star(
                xFraction = r.nextFloat(),
                yFraction = r.nextFloat() * 0.6f,
                radius = 0.8f + r.nextFloat() * 1.8f,
                phase = r.nextFloat(),
                twinkleSpeed = 1f + r.nextFloat() * 4f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        stars.forEach { star ->
            val cycle = (sin(2f * Math.PI.toFloat() * (time * star.twinkleSpeed + star.phase)) + 1f) / 2f
            val alpha = (0.25f + cycle * 0.75f).coerceIn(0f, 1f)
            val radius = star.radius * (0.7f + cycle * 0.5f)
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = radius,
                center = Offset(star.xFraction * size.width, star.yFraction * size.height)
            )
        }
    }
}

@Preview(name = "Stars - Night", widthDp = 360, heightDp = 640)
@Composable
private fun StarsAnimationPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.CLEAR, isDay = false))) {
        StarsAnimation()
    }
}
