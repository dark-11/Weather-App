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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor

private data class CloudLayer(
    val yFraction: Float,
    val scale: Float,
    val speedFraction: Float, // fraction of screen width per loop duration
    val alpha: Float,
    val durationMillis: Int,
    val xOffsets: List<Float> // starting x fractions for repeated clouds
)

/**
 * Slow, multi-layer parallax clouds drifting across the sky.
 */
@Composable
fun CloudyAnimation(modifier: Modifier = Modifier, isDay: Boolean = true) {
    val transition = rememberInfiniteTransition(label = "cloudy")

    val layers = remember {
        listOf(
            CloudLayer(yFraction = 0.18f, scale = 0.9f, speedFraction = 1f, alpha = 0.25f, durationMillis = 70_000, xOffsets = listOf(0f, 0.6f)),
            CloudLayer(yFraction = 0.32f, scale = 1.3f, speedFraction = 1f, alpha = 0.35f, durationMillis = 50_000, xOffsets = listOf(0.2f, 0.8f)),
            CloudLayer(yFraction = 0.46f, scale = 1.7f, speedFraction = 1f, alpha = 0.45f, durationMillis = 35_000, xOffsets = listOf(0.45f, 1.0f))
        )
    }

    val progressByLayer = layers.map { layer ->
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = layer.durationMillis, easing = LinearEasing)
            ),
            label = "cloudProgress"
        )
    }

    val cloudColor = if (isDay) Color.White else Color(0xFFBFC9D6)

    Canvas(modifier = modifier.fillMaxSize()) {
        layers.forEachIndexed { index, layer ->
            val progress by progressByLayer[index]
            val cloudWidth = size.width * 0.55f * layer.scale
            layer.xOffsets.forEach { startFraction ->
                val totalSpan = size.width + cloudWidth
                val x = ((startFraction * size.width) + progress * totalSpan) % totalSpan - cloudWidth
                drawCloud(
                    center = Offset(x, size.height * layer.yFraction),
                    width = cloudWidth,
                    color = cloudColor.copy(alpha = layer.alpha)
                )
            }
        }
    }
}

private fun DrawScope.drawCloud(center: Offset, width: Float, color: Color) {
    val height = width * 0.42f
    val r1 = height * 0.55f
    val r2 = height * 0.75f
    val r3 = height * 0.5f
    val r4 = height * 0.4f

    drawCircle(color = color, radius = r2, center = Offset(center.x, center.y))
    drawCircle(color = color, radius = r1, center = Offset(center.x - width * 0.22f, center.y + r1 * 0.4f))
    drawCircle(color = color, radius = r3, center = Offset(center.x + width * 0.20f, center.y + r3 * 0.3f))
    drawCircle(color = color, radius = r4, center = Offset(center.x + width * 0.38f, center.y + r4 * 0.5f))
    drawCircle(color = color, radius = r4, center = Offset(center.x - width * 0.40f, center.y + r4 * 0.6f))

    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - width * 0.45f, center.y),
        size = androidx.compose.ui.geometry.Size(width * 0.9f, height * 0.55f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(height * 0.3f, height * 0.3f)
    )
}

@Preview(name = "Cloudy - Day", widthDp = 360, heightDp = 640)
@Composable
private fun CloudyAnimationDayPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.CLOUDY, isDay = true))) {
        CloudyAnimation(isDay = true)
    }
}

@Preview(name = "Cloudy - Night", widthDp = 360, heightDp = 640)
@Composable
private fun CloudyAnimationNightPreview() {
    Box(modifier = Modifier.fillMaxSize().background(backgroundBrushFor(WeatherCondition.CLOUDY, isDay = false))) {
        CloudyAnimation(isDay = false)
    }
}
