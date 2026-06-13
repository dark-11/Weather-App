package com.weather.app.presentation.animations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.theme.backgroundBrushFor

/**
 * Full-screen animated background: a gradient driven by [condition] and
 * [isDay], with a layered Canvas animation appropriate for the condition
 * (sun rays, clouds, rain, snow, or a thunderstorm with lightning).
 * At night, a starfield is layered beneath the condition animation.
 */
@Composable
fun WeatherBackground(
    condition: WeatherCondition,
    isDay: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrushFor(condition, isDay))
    ) {
        if (!isDay) {
            StarsAnimation(modifier = Modifier.fillMaxSize())
        }

        when (condition) {
            WeatherCondition.CLEAR -> SunnyAnimation(modifier = Modifier.fillMaxSize(), isDay = isDay)
            WeatherCondition.PARTLY_CLOUDY,
            WeatherCondition.CLOUDY,
            WeatherCondition.FOG -> CloudyAnimation(modifier = Modifier.fillMaxSize(), isDay = isDay)
            WeatherCondition.DRIZZLE,
            WeatherCondition.RAIN -> RainyAnimation(modifier = Modifier.fillMaxSize(), isDay = isDay)
            WeatherCondition.SNOW -> SnowyAnimation(modifier = Modifier.fillMaxSize(), isDay = isDay)
            WeatherCondition.THUNDERSTORM -> ThunderstormAnimation(modifier = Modifier.fillMaxSize(), isDay = isDay)
        }

        content()
    }
}

@Preview(name = "Clear - Day", widthDp = 360, heightDp = 640)
@Composable
private fun WeatherBackgroundClearDayPreview() {
    WeatherBackground(condition = WeatherCondition.CLEAR, isDay = true)
}

@Preview(name = "Clear - Night", widthDp = 360, heightDp = 640)
@Composable
private fun WeatherBackgroundClearNightPreview() {
    WeatherBackground(condition = WeatherCondition.CLEAR, isDay = false)
}

@Preview(name = "Rain - Day", widthDp = 360, heightDp = 640)
@Composable
private fun WeatherBackgroundRainDayPreview() {
    WeatherBackground(condition = WeatherCondition.RAIN, isDay = true)
}

@Preview(name = "Snow - Night", widthDp = 360, heightDp = 640)
@Composable
private fun WeatherBackgroundSnowNightPreview() {
    WeatherBackground(condition = WeatherCondition.SNOW, isDay = false)
}

@Preview(name = "Thunderstorm - Night", widthDp = 360, heightDp = 640)
@Composable
private fun WeatherBackgroundThunderstormNightPreview() {
    WeatherBackground(condition = WeatherCondition.THUNDERSTORM, isDay = false)
}
