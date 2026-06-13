package com.weather.app.domain.model

/**
 * Aggregate weather data for a single location: current conditions plus
 * hourly and daily forecasts.
 */
data class WeatherData(
    val location: City,
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val lastUpdated: Long
)

data class CurrentWeather(
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val pressure: Double,
    val windSpeed: Double,
    val windDirection: Int,
    val uvIndex: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val sunrise: Long,
    val sunset: Long
) {
    val condition: WeatherCondition get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class HourlyForecast(
    val time: Long,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val isDay: Boolean
) {
    val condition: WeatherCondition get() = WeatherCondition.fromWmoCode(weatherCode)
}

data class DailyForecast(
    val date: Long,
    val weatherCode: Int,
    val maxTemperature: Double,
    val minTemperature: Double,
    val sunrise: Long,
    val sunset: Long,
    val uvIndexMax: Double,
    val precipitationProbabilityMax: Int
) {
    val condition: WeatherCondition get() = WeatherCondition.fromWmoCode(weatherCode)
}
