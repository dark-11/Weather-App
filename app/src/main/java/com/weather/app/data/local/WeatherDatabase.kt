package com.weather.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.weather.app.data.local.dao.CityDao
import com.weather.app.data.local.dao.WeatherDao
import com.weather.app.data.local.entity.CityEntity
import com.weather.app.data.local.entity.WeatherCacheEntity

@Database(
    entities = [CityEntity::class, WeatherCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun cityDao(): CityDao
    abstract fun weatherDao(): WeatherDao

    companion object {
        const val DATABASE_NAME = "weather_app.db"
    }
}
