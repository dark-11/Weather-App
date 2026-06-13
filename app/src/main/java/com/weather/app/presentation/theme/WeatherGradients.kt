package com.weather.app.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.weather.app.domain.model.WeatherCondition

/**
 * Returns the vertical background gradient colors for a given weather
 * condition and time of day (day/night).
 */
fun gradientColorsFor(condition: WeatherCondition, isDay: Boolean): List<Color> {
    if (!isDay) {
        return when (condition) {
            WeatherCondition.THUNDERSTORM -> listOf(Color(0xFF0A0E27), Color(0xFF1A1033), Color(0xFF2D1B4E))
            WeatherCondition.RAIN, WeatherCondition.DRIZZLE -> listOf(Color(0xFF0F1C2E), Color(0xFF1B2A40), Color(0xFF2C3E50))
            WeatherCondition.SNOW -> listOf(Color(0xFF1A2332), Color(0xFF2B3A4F), Color(0xFF3E5266))
            WeatherCondition.FOG -> listOf(Color(0xFF1C2128), Color(0xFF2E343C), Color(0xFF3D444D))
            WeatherCondition.CLOUDY, WeatherCondition.PARTLY_CLOUDY -> listOf(Color(0xFF141E30), Color(0xFF243B55), Color(0xFF2C4364))
            WeatherCondition.CLEAR -> listOf(Color(0xFF02050E), Color(0xFF0D1B3E), Color(0xFF1B2A5C))
        }
    }
    return when (condition) {
        WeatherCondition.CLEAR -> listOf(Color(0xFF2E97F7), Color(0xFF55B7F5), Color(0xFFFFD27A))
        WeatherCondition.PARTLY_CLOUDY -> listOf(Color(0xFF4A90D9), Color(0xFF6FAEDC), Color(0xFFA9C9E8))
        WeatherCondition.CLOUDY -> listOf(Color(0xFF6E8898), Color(0xFF8FA3AE), Color(0xFFB7C3CB))
        WeatherCondition.FOG -> listOf(Color(0xFF9CA9B5), Color(0xFFB7C2CB), Color(0xFFD3DBE0))
        WeatherCondition.DRIZZLE, WeatherCondition.RAIN -> listOf(Color(0xFF44546B), Color(0xFF5B7185), Color(0xFF87A0B4))
        WeatherCondition.SNOW -> listOf(Color(0xFF7FA9C9), Color(0xFFB6D4E8), Color(0xFFE8F3FA))
        WeatherCondition.THUNDERSTORM -> listOf(Color(0xFF232746), Color(0xFF3A3F6B), Color(0xFF565C8C))
    }
}

fun backgroundBrushFor(condition: WeatherCondition, isDay: Boolean): Brush =
    Brush.verticalGradient(gradientColorsFor(condition, isDay))

/** Dark text/icons on light (day) backgrounds, bright on dark (night) backgrounds. */
fun contentColorFor(isDay: Boolean): Color = if (isDay) OnLightSurface else OnDarkSurface
