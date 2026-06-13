package com.weather.app.data.mappers

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.weather.app.data.local.entity.WeatherCacheEntity
import com.weather.app.data.remote.dto.WeatherResponseDto
import com.weather.app.domain.model.City
import com.weather.app.domain.model.CurrentWeather
import com.weather.app.domain.model.DailyForecast
import com.weather.app.domain.model.HourlyForecast
import com.weather.app.domain.model.WeatherData

private val gson = Gson()

fun WeatherResponseDto.toDomain(location: City): WeatherData {
    val current = current.toDomain(daily = daily)
    val hourly = hourly.toDomain()
    val daily = daily.toDomain()
    return WeatherData(
        location = location.copy(timezone = timezone),
        current = current,
        hourly = hourly,
        daily = daily,
        lastUpdated = System.currentTimeMillis()
    )
}

private fun com.weather.app.data.remote.dto.CurrentDto.toDomain(
    daily: com.weather.app.data.remote.dto.DailyDto
): CurrentWeather = CurrentWeather(
    temperature = temperature,
    feelsLike = apparentTemperature,
    humidity = relativeHumidity,
    pressure = surfacePressure,
    windSpeed = windSpeed,
    windDirection = windDirection,
    uvIndex = daily.uvIndexMax.firstOrNull() ?: 0.0,
    weatherCode = weatherCode,
    isDay = isDay == 1,
    sunrise = daily.sunrise.firstOrNull()?.let { DateTimeUtils.parseLocalDateTimeToEpochMillis(it) } ?: 0L,
    sunset = daily.sunset.firstOrNull()?.let { DateTimeUtils.parseLocalDateTimeToEpochMillis(it) } ?: 0L
)

private fun com.weather.app.data.remote.dto.HourlyDto.toDomain(): List<HourlyForecast> =
    time.indices.map { i ->
        HourlyForecast(
            time = DateTimeUtils.parseLocalDateTimeToEpochMillis(time[i]),
            temperature = temperature[i],
            weatherCode = weatherCode[i],
            precipitationProbability = precipitationProbability.getOrElse(i) { 0 },
            isDay = isDay.getOrElse(i) { 1 } == 1
        )
    }

private fun com.weather.app.data.remote.dto.DailyDto.toDomain(): List<DailyForecast> =
    time.indices.map { i ->
        DailyForecast(
            date = DateTimeUtils.parseLocalDateTimeToEpochMillis(time[i]),
            weatherCode = weatherCode[i],
            maxTemperature = temperatureMax[i],
            minTemperature = temperatureMin[i],
            sunrise = DateTimeUtils.parseLocalDateTimeToEpochMillis(sunrise[i]),
            sunset = DateTimeUtils.parseLocalDateTimeToEpochMillis(sunset[i]),
            uvIndexMax = uvIndexMax.getOrElse(i) { 0.0 },
            precipitationProbabilityMax = precipitationProbabilityMax.getOrElse(i) { 0 }
        )
    }

fun WeatherData.toCacheEntity(locationKey: String): WeatherCacheEntity = WeatherCacheEntity(
    locationKey = locationKey,
    cityName = location.name,
    country = location.country,
    admin1 = location.admin1,
    latitude = location.latitude,
    longitude = location.longitude,
    timezone = location.timezone,
    currentJson = gson.toJson(current),
    hourlyJson = gson.toJson(hourly),
    dailyJson = gson.toJson(daily),
    lastUpdated = lastUpdated
)

fun WeatherCacheEntity.toDomain(): WeatherData {
    val hourlyType = object : TypeToken<List<HourlyForecast>>() {}.type
    val dailyType = object : TypeToken<List<DailyForecast>>() {}.type
    return WeatherData(
        location = City(
            name = cityName,
            country = country,
            admin1 = admin1,
            latitude = latitude,
            longitude = longitude,
            timezone = timezone
        ),
        current = gson.fromJson(currentJson, CurrentWeather::class.java),
        hourly = gson.fromJson(hourlyJson, hourlyType),
        daily = gson.fromJson(dailyJson, dailyType),
        lastUpdated = lastUpdated
    )
}

/** Stable cache key for a location, rounded to ~1m precision. */
fun locationKey(latitude: Double, longitude: Double): String =
    "%.4f_%.4f".format(latitude, longitude)
