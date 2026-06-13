package com.weather.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.weather.app.data.local.entity.WeatherCacheEntity

@Dao
interface WeatherDao {

    @Query("SELECT * FROM weather_cache WHERE locationKey = :locationKey LIMIT 1")
    suspend fun getCachedWeather(locationKey: String): WeatherCacheEntity?

    @Upsert
    suspend fun upsert(weather: WeatherCacheEntity)
}
