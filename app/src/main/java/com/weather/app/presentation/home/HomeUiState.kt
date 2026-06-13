package com.weather.app.presentation.home

import com.weather.app.domain.model.WeatherData

/** UI state for the Home (and Details) screen. */
sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val weather: WeatherData) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
