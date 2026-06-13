package com.weather.app.domain.repository

import com.weather.app.domain.model.City
import com.weather.app.domain.model.WeatherData

interface WeatherRepository {

    /**
     * Returns weather for [city]. If [forceRefresh] is false and a fresh cached
     * copy exists, the cache is returned; otherwise the network is queried and
     * the cache updated.
     */
    suspend fun getWeather(city: City, forceRefresh: Boolean = false): Result<WeatherData>

    /**
     * Returns the most recently cached weather, if any.
     */
    suspend fun getCachedWeather(latitude: Double, longitude: Double): WeatherData?
}
