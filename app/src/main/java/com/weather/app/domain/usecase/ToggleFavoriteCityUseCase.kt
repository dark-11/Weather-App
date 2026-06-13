package com.weather.app.domain.usecase

import com.weather.app.domain.model.City
import com.weather.app.domain.repository.CityRepository
import javax.inject.Inject

/** Toggles whether [city] is saved as a favorite. */
class ToggleFavoriteCityUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(city: City) = cityRepository.toggleFavorite(city)
}
