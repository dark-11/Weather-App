package com.weather.app.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.weather.app.domain.model.WeatherCondition

/**
 * Maps a [WeatherCondition] (and time of day) to a representative Material icon.
 * Used in compact contexts (hourly row, daily list) where a full animated
 * scene would be too heavy.
 */
fun weatherIconFor(condition: WeatherCondition, isDay: Boolean): ImageVector = when (condition) {
    WeatherCondition.CLEAR -> if (isDay) Icons.Filled.WbSunny else Icons.Filled.NightsStay
    WeatherCondition.PARTLY_CLOUDY -> if (isDay) Icons.Filled.WbCloudy else Icons.Filled.CloudQueue
    WeatherCondition.CLOUDY -> Icons.Filled.Cloud
    WeatherCondition.FOG -> Icons.Filled.CloudQueue
    WeatherCondition.DRIZZLE -> Icons.Filled.Grain
    WeatherCondition.RAIN -> Icons.Filled.WaterDrop
    WeatherCondition.SNOW -> Icons.Filled.AcUnit
    WeatherCondition.THUNDERSTORM -> Icons.Filled.Bolt
}

/** Human-readable label for a weather condition, e.g. for accessibility/details. */
fun weatherLabelFor(condition: WeatherCondition): String = when (condition) {
    WeatherCondition.CLEAR -> "Clear sky"
    WeatherCondition.PARTLY_CLOUDY -> "Partly cloudy"
    WeatherCondition.CLOUDY -> "Cloudy"
    WeatherCondition.FOG -> "Foggy"
    WeatherCondition.DRIZZLE -> "Drizzle"
    WeatherCondition.RAIN -> "Rain"
    WeatherCondition.SNOW -> "Snow"
    WeatherCondition.THUNDERSTORM -> "Thunderstorm"
}

val WindIcon: ImageVector get() = Icons.Filled.Air
