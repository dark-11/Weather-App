package com.weather.app.domain.usecase

import com.weather.app.domain.model.City
import com.weather.app.domain.repository.CityRepository
import javax.inject.Inject

/** Records [city] as a recent search. */
class AddRecentCityUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    suspend operator fun invoke(city: City) = cityRepository.addRecentCity(city)
}
