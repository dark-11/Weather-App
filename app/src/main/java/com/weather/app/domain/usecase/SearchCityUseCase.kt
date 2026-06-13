package com.weather.app.domain.usecase

import com.weather.app.domain.model.City
import com.weather.app.domain.repository.CityRepository
import javax.inject.Inject

/** Searches for cities matching a free-text query. */
class SearchCityUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(query: String): Result<List<City>> {
        if (query.isBlank()) return Result.success(emptyList())
        return cityRepository.searchCities(query.trim())
    }
}
