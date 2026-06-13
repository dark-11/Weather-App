package com.weather.app.domain.repository

import com.weather.app.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {

    /** Searches cities by name using the geocoding API. */
    suspend fun searchCities(query: String): Result<List<City>>

    /** Recently searched/selected cities, most recent first. */
    fun getRecentCities(): Flow<List<City>>

    /** Favorite cities saved by the user. */
    fun getFavoriteCities(): Flow<List<City>>

    /** Records [city] as a recent search. */
    suspend fun addRecentCity(city: City)

    /** Clears the recent search history (favorites are unaffected). */
    suspend fun clearRecentCities()

    /** Toggles favorite status for [city]. */
    suspend fun toggleFavorite(city: City)

    /** Returns whether [city] is currently a favorite. */
    suspend fun isFavorite(latitude: Double, longitude: Double): Boolean
}
