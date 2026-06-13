package com.weather.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cached weather payload for a location. The forecast lists are stored as
 * pre-serialized JSON to avoid a sprawl of child tables/type converters.
 */
@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val locationKey: String,
    val cityName: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val currentJson: String,
    val hourlyJson: String,
    val dailyJson: String,
    val lastUpdated: Long
)
