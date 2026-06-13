package com.weather.app.presentation.skycycle

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.weather.app.presentation.animations.StarsAnimation
import com.weather.app.presentation.theme.OnDarkSurface
import com.weather.app.presentation.theme.OnLightSurface
import com.weather.app.presentation.theme.WeatherAppTheme
import kotlin.math.PI
import kotlin.math.sin

/** Duration of one full simulated day/night cycle. */
private const val CYCLE_DURATION_MS = 24_000

@Composable
fun SkyCycleScreen(onNavigateBack: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "dayNightCycle")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = CYCLE_DURATION_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    val flap by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wingFlap"
    )

    val skyColors = skyColorsFor(progress)
    val night = nightFactor(progress)
    val textColor = lerp(OnLightSurface, OnDarkSurface, night)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(skyColors))
    ) {
        StarsAnimation(modifier = Modifier.fillMaxSize().alpha(night))

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawSun(progress, size)
            drawMoon(progress, size)
            drawBirds(progress, flap, size)
            drawHills(size, night)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
                }
//                Text(
//                    text = "Day & Night Cycle",
//                    style = MaterialTheme.typography.titleLarge,
//                    color = textColor,
//                    fontWeight = FontWeight.SemiBold
//                )
            }

//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .weight(1f),
//                contentAlignment = Alignment.BottomCenter
//            ) {
//                Text(
//                    text = phaseLabel(progress),
//                    style = MaterialTheme.typography.displaySmall,
//                    color = textColor,
//                    fontWeight = FontWeight.Light,
//                    modifier = Modifier.padding(bottom = 48.dp)
//                )
//            }
        }
    }
}

/** Position along a rising-and-setting arc, for [t] in 0..1 (horizon to horizon). */
private fun celestialPosition(t: Float, size: Size): Offset {
    val horizonY = size.height * 0.78f
    val arcHeight = size.height * 0.62f
    val x = t * size.width
    val y = horizonY - (sin(Math.PI * t) * arcHeight).toFloat()
    return Offset(x, y)
}

private fun DrawScope.drawSun(progress: Float, size: Size) {
    val alpha = sunAlpha(progress)
    if (alpha <= 0f) return
    val t = (progress / 0.5f).coerceIn(0f, 1f)
    val pos = celestialPosition(t, size)
    val coreRadius = size.minDimension * 0.07f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF59D).copy(alpha = alpha * 0.55f),
                Color(0xFFFFC107).copy(alpha = alpha * 0.18f),
                Color.Transparent
            ),
            center = pos,
            radius = coreRadius * 4.5f
        ),
        radius = coreRadius * 4.5f,
        center = pos
    )
    drawCircle(
        color = Color(0xFFFFEB3B).copy(alpha = alpha),
        radius = coreRadius,
        center = pos
    )
}

private fun DrawScope.drawMoon(progress: Float, size: Size) {
    val alpha = moonAlpha(progress)
    if (alpha <= 0f) return
    val t = ((progress - MOON_START) / (MOON_END - MOON_START)).coerceIn(0f, 1f)
    val pos = celestialPosition(t, size)
    val coreRadius = size.minDimension * 0.06f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFE8EAF6).copy(alpha = alpha * 0.35f),
                Color.Transparent
            ),
            center = pos,
            radius = coreRadius * 3.5f
        ),
        radius = coreRadius * 3.5f,
        center = pos
    )
    drawCircle(color = Color(0xFFF5F5F5).copy(alpha = alpha), radius = coreRadius, center = pos)
    drawCircle(
        color = Color(0xFFCFD8DC).copy(alpha = alpha * 0.6f),
        radius = coreRadius * 0.22f,
        center = pos + Offset(coreRadius * 0.35f, -coreRadius * 0.25f)
    )
    drawCircle(
        color = Color(0xFFCFD8DC).copy(alpha = alpha * 0.5f),
        radius = coreRadius * 0.15f,
        center = pos + Offset(-coreRadius * 0.3f, coreRadius * 0.25f)
    )
}

/** Progress fraction for noon (mid-sun). */
private const val BIRDS_START = 0.25f

/** Progress fraction for 4:00 PM. */
private const val BIRDS_END = 10f / 24f

private fun birdsAlpha(progress: Float): Float {
    if (progress < BIRDS_START || progress > BIRDS_END) return 0f
    val t = (progress - BIRDS_START) / (BIRDS_END - BIRDS_START)
    return when {
        t < 0.15f -> t / 0.15f
        t > 0.85f -> (1f - t) / 0.15f
        else -> 1f
    }
}

private fun DrawScope.drawBirds(progress: Float, flap: Float, size: Size) {
    val alpha = birdsAlpha(progress)
    if (alpha <= 0f) return
    val t = ((progress - BIRDS_START) / (BIRDS_END - BIRDS_START)).coerceIn(0f, 1f)
    val color = Color(0xFF3E3E3E).copy(alpha = alpha)
    val baseY = size.height * 0.22f
    val flockOffsets = listOf(
        Offset(-0.10f, 0f) to 0.0f,
        Offset(0.0f, 0.05f) to 0.25f,
        Offset(0.10f, -0.03f) to 0.5f,
        Offset(0.20f, 0.04f) to 0.75f
    )
    flockOffsets.forEach { (offset, flapPhase) ->
        val center = Offset(
            x = size.width * (-0.1f + t * 1.2f) + size.width * offset.x,
            y = baseY + size.height * offset.y
        )
        val wing = sin((flap + flapPhase) * 2f * PI.toFloat())
        drawBird(center, size.minDimension * 0.022f, wing, color)
    }
}

private fun DrawScope.drawBird(center: Offset, wingSpan: Float, wing: Float, color: Color) {
    val lift = wingSpan * 0.7f * wing
    val path = Path().apply {
        moveTo(center.x - wingSpan, center.y - lift)
        lineTo(center.x, center.y)
        lineTo(center.x + wingSpan, center.y - lift)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = wingSpan * 0.22f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawHills(size: Size, night: Float) {
    val horizonY = size.height * 0.82f
    val color = lerp(Color(0xFF6FBF73), Color(0xFF101A2E), night)
    val path = Path().apply {
        moveTo(0f, horizonY + 40f)
        cubicTo(
            size.width * 0.2f, horizonY - 30f,
            size.width * 0.35f, horizonY + 25f,
            size.width * 0.5f, horizonY - 10f
        )
        cubicTo(
            size.width * 0.7f, horizonY - 45f,
            size.width * 0.85f, horizonY + 15f,
            size.width, horizonY - 20f
        )
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(path, color = color)
}

/** Vertical gradient sky colors for the given point in the day/night cycle. */
private val skyKeyframes: List<Pair<Float, List<Color>>> = listOf(
    0f to listOf(Color(0xFFFFB385), Color(0xFFFFD9A0), Color(0xFFFFF3D6)),
    0.25f to listOf(Color(0xFF4FC3F7), Color(0xFF81D4FA), Color(0xFFE1F5FE)),
    0.5f to listOf(Color(0xFFFF7E5F), Color(0xFFEB6B73), Color(0xFF6A4C93)),
    0.75f to listOf(Color(0xFF0D1B3E), Color(0xFF16213E), Color(0xFF1F3057)),
    1f to listOf(Color(0xFFFFB385), Color(0xFFFFD9A0), Color(0xFFFFF3D6))
)

private fun skyColorsFor(progress: Float): List<Color> {
    for (i in 0 until skyKeyframes.size - 1) {
        val (startFraction, startColors) = skyKeyframes[i]
        val (endFraction, endColors) = skyKeyframes[i + 1]
        if (progress in startFraction..endFraction) {
            val localT = if (endFraction == startFraction) 0f else (progress - startFraction) / (endFraction - startFraction)
            return startColors.indices.map { index -> lerp(startColors[index], endColors[index], localT) }
        }
    }
    return skyKeyframes.last().second
}

/** 0 during the day, ramping to 1 through dusk, and back to 0 through dawn. */
private fun nightFactor(progress: Float): Float = when {
    progress < 0.55f -> 0f
    progress < 0.65f -> (progress - 0.55f) / 0.1f
    progress < 0.9f -> 1f
    progress < 1f -> 1f - (progress - 0.9f) / 0.1f
    else -> 0f
}

private fun sunAlpha(progress: Float): Float {
    if (progress >= 0.5f) return 0f
    val t = progress / 0.5f
    return when {
        t < 0.05f -> t / 0.05f
        t > 0.95f -> (1f - t) / 0.05f
        else -> 1f
    }
}

/** Moonrise is delayed so the stars get a chance to fade in first. */
private const val MOON_START = 0.6f
private const val MOON_END = 1f

private fun moonAlpha(progress: Float): Float {
    if (progress < MOON_START) return 0f
    val t = (progress - MOON_START) / (MOON_END - MOON_START)
    return when {
        t < 0.08f -> t / 0.08f
        t > 0.92f -> (1f - t) / 0.08f
        else -> 1f
    }
}

private fun phaseLabel(progress: Float): String = when {
    progress < 0.05f -> "Sunrise"
    progress < 0.45f -> "Day"
    progress < 0.55f -> "Sunset"
    progress < 0.95f -> "Night"
    else -> "Sunrise"
}

@Preview(name = "Sky Cycle")
@Composable
private fun SkyCycleScreenPreview() {
    WeatherAppTheme {
        SkyCycleScreen(onNavigateBack = {})
    }
}
