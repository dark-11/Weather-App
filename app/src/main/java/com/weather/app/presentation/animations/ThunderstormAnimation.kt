package com.weather.app.presentation.animations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Heavy rain combined with randomly timed full-screen lightning flashes and
 * an occasional jagged lightning bolt.
 */
@Composable
fun ThunderstormAnimation(modifier: Modifier = Modifier, isDay: Boolean = true) {
    RainyAnimation(modifier = modifier, isDay = isDay)

    val flashAlpha = remember { Animatable(0f) }
    val boltSeed = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2500, 7000))
            boltSeed.snapTo(Random.nextFloat())
            flashAlpha.snapTo(0.55f)
            flashAlpha.animateTo(0f, animationSpec = tween(durationMillis = 500))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (flashAlpha.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha.value))
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val seed = boltSeed.value
                drawLightningBolt(seed = seed, alpha = flashAlpha.value)
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLightningBolt(seed: Float, alpha: Float) {
    val random = Random((seed * 10000).toInt())
    val startX = size.width * (0.2f + random.nextFloat() * 0.6f)
    var x = startX
    var y = 0f
    val path = Path().apply { moveTo(x, y) }
    val segments = 8
    val segmentHeight = size.height / segments
    repeat(segments) {
        x += (random.nextFloat() - 0.5f) * size.width * 0.12f
        y += segmentHeight
        path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = Color(0xFFFFFFE0).copy(alpha = alpha.coerceIn(0f, 1f)),
        style = Stroke(width = 3f)
    )
}

@Preview(name = "Thunderstorm - Day", widthDp = 360, heightDp = 640)
@Composable
private fun ThunderstormAnimationDayPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.THUNDERSTORM, isDay = true))) {
        ThunderstormAnimation(isDay = true)
    }
}

@Preview(name = "Thunderstorm - Night", widthDp = 360, heightDp = 640)
@Composable
private fun ThunderstormAnimationNightPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.THUNDERSTORM, isDay = false))) {
        ThunderstormAnimation(isDay = false)
    }
}
