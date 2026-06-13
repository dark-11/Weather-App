package com.weather.app.domain.usecase

import com.weather.app.domain.repository.CityRepository
import javax.inject.Inject

/** Clears the recent search history (favorites are unaffected). */
class ClearRecentCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke() = cityRepository.clearRecentCities()
}
