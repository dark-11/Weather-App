package com.weather.app.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weather.app.domain.model.City
import com.weather.app.domain.usecase.ClearRecentCitiesUseCase
import com.weather.app.domain.usecase.GetFavoriteCitiesUseCase
import com.weather.app.domain.usecase.GetRecentCitiesUseCase
import com.weather.app.domain.usecase.SearchCityUseCase
import com.weather.app.domain.usecase.ToggleFavoriteCityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCityUseCase: SearchCityUseCase,
    private val toggleFavoriteCityUseCase: ToggleFavoriteCityUseCase,
    private val clearRecentCitiesUseCase: ClearRecentCitiesUseCase,
    getRecentCitiesUseCase: GetRecentCitiesUseCase,
    getFavoriteCitiesUseCase: GetFavoriteCitiesUseCase
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    private val _resultsState = MutableStateFlow<SearchResultsState>(SearchResultsState.Idle)
    val resultsState: StateFlow<SearchResultsState> = _resultsState

    val recentCities: StateFlow<List<City>> = getRecentCitiesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteCities: StateFlow<List<City>> = getFavoriteCitiesUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _query
                .debounce(350)
                .distinctUntilChanged()
                .collectLatest { text ->
                    if (text.isBlank()) {
                        _resultsState.value = SearchResultsState.Idle
                        return@collectLatest
                    }
                    _resultsState.value = SearchResultsState.Loading
                    searchCityUseCase(text)
                        .onSuccess { _resultsState.value = SearchResultsState.Success(it) }
                        .onFailure { _resultsState.value = SearchResultsState.Error(it.message ?: "Search failed") }
                }
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun toggleFavorite(city: City) {
        viewModelScope.launch { toggleFavoriteCityUseCase(city) }
    }

    fun clearRecentCities() {
        viewModelScope.launch { clearRecentCitiesUseCase() }
    }
}
