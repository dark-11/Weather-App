package com.weather.app.presentation.search

import com.weather.app.domain.model.City

/** UI state for the city search results section. */
sealed interface SearchResultsState {
    object Idle : SearchResultsState
    object Loading : SearchResultsState
    data class Success(val cities: List<City>) : SearchResultsState
    data class Error(val message: String) : SearchResultsState
}
