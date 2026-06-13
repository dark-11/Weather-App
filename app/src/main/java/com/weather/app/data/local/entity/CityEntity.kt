package com.weather.app.data.local.entity

import androidx.room.Entity

/**
 * Stores a city the user has searched for and/or marked as a favorite.
 * [lastSearchedAt] is null for cities that are only favorites, and is used
 * to order the "recent" list.
 */
@Entity(tableName = "cities", primaryKeys = ["latitude", "longitude"])
data class CityEntity(
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val country: String,
    val admin1: String?,
    val timezone: String,
    val isFavorite: Boolean,
    val lastSearchedAt: Long?
)
