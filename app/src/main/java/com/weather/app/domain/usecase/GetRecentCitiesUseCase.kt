package com.weather.app.domain.usecase

import com.weather.app.domain.model.City
import com.weather.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Streams the user's recently searched cities. */
class GetRecentCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository
) {
    operator fun invoke(): Flow<List<City>> = cityRepository.getRecentCities()
}
