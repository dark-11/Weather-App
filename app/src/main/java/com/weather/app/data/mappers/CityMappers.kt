package com.weather.app.data.mappers

import com.weather.app.data.local.entity.CityEntity
import com.weather.app.data.remote.dto.GeocodingResultDto
import com.weather.app.domain.model.City

fun GeocodingResultDto.toDomain(): City = City(
    name = name,
    country = country.orEmpty(),
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone ?: "auto"
)

fun CityEntity.toDomain(): City = City(
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
    timezone = timezone,
    isFavorite = isFavorite
)

fun City.toEntity(isFavorite: Boolean, lastSearchedAt: Long?): CityEntity = CityEntity(
    latitude = latitude,
    longitude = longitude,
    name = name,
    country = country,
    admin1 = admin1,
    timezone = timezone,
    isFavorite = isFavorite,
    lastSearchedAt = lastSearchedAt
)
