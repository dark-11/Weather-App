package com.weather.app.data.remote.api

import com.weather.app.data.remote.dto.GeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Open-Meteo geocoding API (https://geocoding-api.open-meteo.com/v1/). */
interface GeocodingApi {

    @GET("search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingResponseDto
}
