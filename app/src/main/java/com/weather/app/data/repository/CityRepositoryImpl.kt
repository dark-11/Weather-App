package com.weather.app.data.repository

import com.weather.app.data.local.dao.CityDao
import com.weather.app.data.mappers.toDomain
import com.weather.app.data.mappers.toEntity
import com.weather.app.data.remote.api.GeocodingApi
import com.weather.app.domain.model.City
import com.weather.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CityRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val cityDao: CityDao
) : CityRepository {

    override suspend fun searchCities(query: String): Result<List<City>> {
        return try {
            val response = geocodingApi.searchCities(query)
            Result.success(response.results.orEmpty().map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getRecentCities(): Flow<List<City>> =
        cityDao.getRecentCities().map { list -> list.map { it.toDomain() } }

    override fun getFavoriteCities(): Flow<List<City>> =
        cityDao.getFavoriteCities().map { list -> list.map { it.toDomain() } }

    override suspend fun addRecentCity(city: City) {
        val existing = cityDao.getCity(city.latitude, city.longitude)
        cityDao.upsert(
            city.toEntity(
                isFavorite = existing?.isFavorite ?: false,
                lastSearchedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun toggleFavorite(city: City) {
        val existing = cityDao.getCity(city.latitude, city.longitude)
        cityDao.upsert(
            city.toEntity(
                isFavorite = !(existing?.isFavorite ?: false),
                lastSearchedAt = existing?.lastSearchedAt
            )
        )
    }

    override suspend fun isFavorite(latitude: Double, longitude: Double): Boolean {
        return cityDao.getCity(latitude, longitude)?.isFavorite ?: false
    }

    override suspend fun clearRecentCities() {
        cityDao.clearRecentCities()
    }
}
