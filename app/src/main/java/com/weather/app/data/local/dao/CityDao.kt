package com.weather.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.weather.app.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Query("SELECT * FROM cities WHERE lastSearchedAt IS NOT NULL ORDER BY lastSearchedAt DESC LIMIT 10")
    fun getRecentCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteCities(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE latitude = :latitude AND longitude = :longitude LIMIT 1")
    suspend fun getCity(latitude: Double, longitude: Double): CityEntity?

    @Upsert
    suspend fun upsert(city: CityEntity)

    @Query("UPDATE cities SET lastSearchedAt = NULL")
    suspend fun clearRecentCities()
}
