package com.weather.app.data.repository

import com.weather.app.data.local.dao.WeatherDao
import com.weather.app.data.mappers.locationKey
import com.weather.app.data.mappers.toCacheEntity
import com.weather.app.data.mappers.toDomain
import com.weather.app.data.remote.api.OpenMeteoApi
import com.weather.app.domain.model.City
import com.weather.app.domain.model.WeatherData
import com.weather.app.domain.repository.WeatherRepository
import javax.inject.Inject

private const val CACHE_FRESHNESS_MS = 30 * 60 * 1000L // 30 minutes

class WeatherRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi,
    private val weatherDao: WeatherDao
) : WeatherRepository {

    override suspend fun getWeather(city: City, forceRefresh: Boolean): Result<WeatherData> {
        val key = locationKey(city.latitude, city.longitude)

        if (!forceRefresh) {
            val cached = weatherDao.getCachedWeather(key)
            if (cached != null && System.currentTimeMillis() - cached.lastUpdated < CACHE_FRESHNESS_MS) {
                return Result.success(cached.toDomain())
            }
        }

        return try {
            val response = api.getForecast(latitude = city.latitude, longitude = city.longitude)
            val weather = response.toDomain(city)
            weatherDao.upsert(weather.toCacheEntity(key))
            Result.success(weather)
        } catch (e: Exception) {
            val cached = weatherDao.getCachedWeather(key)
            if (cached != null) {
                Result.success(cached.toDomain())
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun getCachedWeather(latitude: Double, longitude: Double): WeatherData? {
        return weatherDao.getCachedWeather(locationKey(latitude, longitude))?.toDomain()
    }
}
