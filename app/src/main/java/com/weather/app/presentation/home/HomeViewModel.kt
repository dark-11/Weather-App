package com.weather.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weather.app.domain.model.City
import com.weather.app.domain.usecase.AddRecentCityUseCase
import com.weather.app.domain.usecase.GetFavoriteCitiesUseCase
import com.weather.app.domain.usecase.GetRecentCitiesUseCase
import com.weather.app.domain.usecase.GetWeatherUseCase
import com.weather.app.domain.usecase.ToggleFavoriteCityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Default location shown on first launch, before any city has been searched. */
private val DEFAULT_CITY = City(
    name = "New Delhi",
    country = "India",
    admin1 = "Delhi",
    latitude = 28.6139,
    longitude = 77.2090
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getWeatherUseCase: GetWeatherUseCase,
    private val getRecentCitiesUseCase: GetRecentCitiesUseCase,
    private val getFavoriteCitiesUseCase: GetFavoriteCitiesUseCase,
    private val addRecentCityUseCase: AddRecentCityUseCase,
    private val toggleFavoriteCityUseCase: ToggleFavoriteCityUseCase
) : ViewModel() {

    private val _currentCity = MutableStateFlow(DEFAULT_CITY)
    val currentCity: StateFlow<City> = _currentCity

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    val isFavorite: StateFlow<Boolean> = combine(
        _currentCity,
        getFavoriteCitiesUseCase()
    ) { city, favorites ->
        favorites.any { it.latitude == city.latitude && it.longitude == city.longitude }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        viewModelScope.launch {
            val lastCity = getRecentCitiesUseCase().first().firstOrNull()
            if (lastCity != null) {
                _currentCity.value = lastCity
            }
            loadWeather(_currentCity.value)
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch {
            _currentCity.value = city
            addRecentCityUseCase(city)
            loadWeather(city)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            loadWeather(_currentCity.value, forceRefresh = true)
            _isRefreshing.value = false
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            toggleFavoriteCityUseCase(_currentCity.value)
        }
    }

    private suspend fun loadWeather(city: City, forceRefresh: Boolean = false) {
        if (_uiState.value !is HomeUiState.Success) {
            _uiState.value = HomeUiState.Loading
        }
        getWeatherUseCase(city, forceRefresh)
            .onSuccess { _uiState.value = HomeUiState.Success(it) }
            .onFailure { _uiState.value = HomeUiState.Error(it.message ?: "Unable to load weather") }
    }
}
