package com.weather.app.presentation.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.weather.app.domain.model.City
import com.weather.app.domain.model.WeatherCondition
import com.weather.app.presentation.animations.WeatherBackground
import com.weather.app.presentation.home.HomeViewModel
import com.weather.app.presentation.navigation.Screen
import com.weather.app.presentation.theme.OnLightSurface
import com.weather.app.presentation.theme.WeatherAppTheme

@Composable
fun SearchScreen(
    navController: NavController,
    onNavigateBack: () -> Unit,
    searchViewModel: SearchViewModel = hiltViewModel()
) {
    val homeViewModel: HomeViewModel = hiltViewModel(
        navController.getBackStackEntry(Screen.Home.route)
    )

    val query by searchViewModel.query.collectAsState()
    val resultsState by searchViewModel.resultsState.collectAsState()
    val recentCities by searchViewModel.recentCities.collectAsState()
    val favoriteCities by searchViewModel.favoriteCities.collectAsState()

    val onCitySelected: (City) -> Unit = { city ->
        homeViewModel.selectCity(city)
        onNavigateBack()
    }

    WeatherBackground(condition = WeatherCondition.PARTLY_CLOUDY, isDay = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = OnLightSurface)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Search",
                    style = MaterialTheme.typography.titleLarge,
                    color = OnLightSurface,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = query,
                onValueChange = searchViewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search for a city", color = OnLightSurface.copy(alpha = 0.6f)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = OnLightSurface) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = OnLightSurface,
                    unfocusedTextColor = OnLightSurface,
                    focusedBorderColor = OnLightSurface,
                    unfocusedBorderColor = OnLightSurface.copy(alpha = 0.4f),
                    cursorColor = OnLightSurface,
                    focusedLeadingIconColor = OnLightSurface,
                    unfocusedLeadingIconColor = OnLightSurface.copy(alpha = 0.7f)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (val state = resultsState) {
                is SearchResultsState.Idle -> {
                    BrowseLists(
                        recentCities = recentCities,
                        favoriteCities = favoriteCities,
                        onCitySelected = onCitySelected,
                        onToggleFavorite = searchViewModel::toggleFavorite,
                        onClearRecent = searchViewModel::clearRecentCities,
                        isFavorite = { city -> favoriteCities.any { it.latitude == city.latitude && it.longitude == city.longitude } }
                    )
                }
                is SearchResultsState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OnLightSurface)
                }
                is SearchResultsState.Error -> Text(
                    text = state.message,
                    color = OnLightSurface,
                    modifier = Modifier.padding(top = 24.dp)
                )
                is SearchResultsState.Success -> SearchResultsList(
                    cities = state.cities,
                    onCitySelected = onCitySelected,
                    onToggleFavorite = searchViewModel::toggleFavorite,
                    isFavorite = { city -> favoriteCities.any { it.latitude == city.latitude && it.longitude == city.longitude } }
                )
            }
        }
    }
}

@Composable
private fun BrowseLists(
    recentCities: List<City>,
    favoriteCities: List<City>,
    onCitySelected: (City) -> Unit,
    onToggleFavorite: (City) -> Unit,
    onClearRecent: () -> Unit,
    isFavorite: (City) -> Boolean
) {
    LazyColumn {
        if (favoriteCities.isNotEmpty()) {
            item { SectionHeader(title = "Favorites", icon = Icons.Filled.Favorite) }
            items(favoriteCities, key = { "fav_${it.latitude}_${it.longitude}" }) { city ->
                CityRow(city = city, isFavorite = true, onClick = { onCitySelected(city) }, onToggleFavorite = { onToggleFavorite(city) })
            }
        }
        if (recentCities.isNotEmpty()) {
            item {
                SectionHeader(title = "Recent Searches", icon = Icons.Filled.History) {
                    TextButton(onClick = onClearRecent) {
                        Text(text = "Clear", color = OnLightSurface.copy(alpha = 0.8f))
                    }
                }
            }
            items(recentCities, key = { "recent_${it.latitude}_${it.longitude}" }) { city ->
                CityRow(city = city, isFavorite = isFavorite(city), onClick = { onCitySelected(city) }, onToggleFavorite = { onToggleFavorite(city) })
            }
        }
        if (favoriteCities.isEmpty() && recentCities.isEmpty()) {
            item {
                Text(
                    text = "Search for a city to see weather and add it to your favorites.",
                    color = OnLightSurface.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchResultsList(
    cities: List<City>,
    onCitySelected: (City) -> Unit,
    onToggleFavorite: (City) -> Unit,
    isFavorite: (City) -> Boolean
) {
    if (cities.isEmpty()) {
        Text(
            text = "No cities found.",
            color = OnLightSurface.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 24.dp)
        )
        return
    }
    LazyColumn {
        items(cities, key = { "${it.latitude}_${it.longitude}" }) { city ->
            CityRow(city = city, isFavorite = isFavorite(city), onClick = { onCitySelected(city) }, onToggleFavorite = { onToggleFavorite(city) })
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = OnLightSurface.copy(alpha = 0.8f), modifier = Modifier.padding(end = 8.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = OnLightSurface)
        }
        trailing()
    }
}

@Composable
private fun CityRow(
    city: City,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onClick)
        ) {
            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = OnLightSurface.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = city.name, color = OnLightSurface, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(
                    text = listOfNotNull(city.admin1, city.country).joinToString(", "),
                    color = OnLightSurface.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        IconButton(onClick = onToggleFavorite) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = "Toggle favorite",
                tint = OnLightSurface
            )
        }
    }
}

@Preview(name = "Light Mode (Day)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode (Night)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SearchScreenPreview() {
    val favoriteCities = listOf(
        City(name = "New Delhi", country = "India", admin1 = "Delhi", latitude = 28.6139, longitude = 77.2090, isFavorite = true)
    )
    val recentCities = listOf(
        City(name = "Mumbai", country = "India", admin1 = "Maharashtra", latitude = 19.0760, longitude = 72.8777),
        City(name = "London", country = "United Kingdom", admin1 = "England", latitude = 51.5072, longitude = -0.1276)
    )
    WeatherAppTheme {
        WeatherBackground(condition = WeatherCondition.PARTLY_CLOUDY, isDay = true) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                BrowseLists(
                    recentCities = recentCities,
                    favoriteCities = favoriteCities,
                    onCitySelected = {},
                    onToggleFavorite = {},
                    onClearRecent = {},
                    isFavorite = { city -> favoriteCities.any { it.latitude == city.latitude && it.longitude == city.longitude } }
                )
            }
        }
    }
}
