package com.weather.app.domain.usecase

import com.weather.app.domain.model.City
import com.weather.app.domain.model.WeatherData
import com.weather.app.domain.repository.WeatherRepository
import javax.inject.Inject

/**
 * Fetches weather for a given [City], applying an offline-first strategy
 * via [WeatherRepository].
 */
class GetWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(city: City, forceRefresh: Boolean = false): Result<WeatherData> {
        return weatherRepository.getWeather(city, forceRefresh)
    }
}
