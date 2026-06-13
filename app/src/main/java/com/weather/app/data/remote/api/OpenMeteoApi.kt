package com.weather.app.data.remote.api

import com.weather.app.data.remote.dto.WeatherResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Open-Meteo forecast API (https://api.open-meteo.com/v1/). */
interface OpenMeteoApi {

    @GET("forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 8
    ): WeatherResponseDto

    companion object {
        const val CURRENT_FIELDS = "temperature_2m,relative_humidity_2m,apparent_temperature," +
            "is_day,weather_code,surface_pressure,wind_speed_10m,wind_direction_10m"
        const val HOURLY_FIELDS = "temperature_2m,weather_code,precipitation_probability,is_day,uv_index"
        const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset," +
            "uv_index_max,precipitation_probability_max"
    }
}
