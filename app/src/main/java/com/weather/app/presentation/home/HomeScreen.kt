package com.weather.app.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.weather.app.domain.model.HourlyForecast
import com.weather.app.domain.model.WeatherData
import com.weather.app.presentation.animations.WeatherBackground
import com.weather.app.presentation.components.GlassCard
import com.weather.app.presentation.components.weatherIconFor
import com.weather.app.presentation.components.weatherLabelFor
import com.weather.app.presentation.theme.WeatherAppTheme
import com.weather.app.presentation.theme.contentColorFor
import com.weather.app.presentation.util.formatDayOfWeek
import com.weather.app.presentation.util.formatFullDate
import com.weather.app.presentation.util.formatHour
import com.weather.app.presentation.util.formatTemperature
import com.weather.app.presentation.util.formatTime
import com.weather.app.presentation.util.isSameUtcDay

@Composable
fun HomeScreen(
    onNavigateToSearch: () -> Unit,
    onNavigateToDetails: () -> Unit,
    onNavigateToSkyCycle: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentCity by viewModel.currentCity.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val condition = (uiState as? HomeUiState.Success)?.weather?.current?.condition
        ?: com.weather.app.domain.model.WeatherCondition.CLEAR
    val isDay = (uiState as? HomeUiState.Success)?.weather?.current?.isDay ?: true

    WeatherBackground(condition = condition, isDay = isDay) {
        CompositionLocalProvider(LocalContentColor provides contentColorFor(isDay)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                HomeTopBar(
                    cityName = currentCity.name,
                    isFavorite = isFavorite,
                    isRefreshing = isRefreshing,
                    onSearchClick = onNavigateToSearch,
                    onFavoriteClick = viewModel::toggleFavorite,
                    onRefreshClick = viewModel::refresh,
                    onSkyCycleClick = onNavigateToSkyCycle,
                    onSettingsClick = onNavigateToSettings
                )

                when (val state = uiState) {
                    is HomeUiState.Loading -> LoadingContent()
                    is HomeUiState.Error -> ErrorContent(message = state.message, onRetry = viewModel::refresh)
                    is HomeUiState.Success -> HomeContent(
                        weather = state.weather,
                        onNavigateToDetails = onNavigateToDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    cityName: String,
    isFavorite: Boolean,
    isRefreshing: Boolean,
    onSearchClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onSkyCycleClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Toggle favorite",
                    tint = LocalContentColor.current
                )
            }
            Text(
                text = cityName,
                style = MaterialTheme.typography.titleLarge,
                color = LocalContentColor.current,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp).padding(end = 8.dp),
                    color = LocalContentColor.current,
                    strokeWidth = 2.dp
                )
            } else {
                IconButton(onClick = onRefreshClick) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh", tint = LocalContentColor.current)
                }
            }
            IconButton(onClick = onSearchClick) {
                Icon(Icons.Filled.Search, contentDescription = "Search city", tint = LocalContentColor.current)
            }
            IconButton(onClick = onSkyCycleClick) {
                Icon(Icons.Filled.Brightness4, contentDescription = "Day & night cycle", tint = LocalContentColor.current)
            }
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = LocalContentColor.current)
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = LocalContentColor.current)
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Couldn't load weather", color = LocalContentColor.current, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = message, color = LocalContentColor.current.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(16.dp))
            IconButton(onClick = onRetry) {
                Icon(Icons.Filled.Refresh, contentDescription = "Retry", tint = LocalContentColor.current)
            }
        }
    }
}

@Composable
private fun HomeContent(
    weather: WeatherData,
    onNavigateToDetails: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        HeroSection(weather = weather)
        Spacer(modifier = Modifier.height(28.dp))
        HourlyForecastRow(hourly = weather.hourly)
        Spacer(modifier = Modifier.height(20.dp))
        WeeklyForecastList(daily = weather.daily, onNavigateToDetails = onNavigateToDetails)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HeroSection(weather: WeatherData) {
    val current = weather.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formatTemperature(current.temperature),
            style = MaterialTheme.typography.displayLarge,
            color = LocalContentColor.current
        )
        Text(
            text = "${formatTime(System.currentTimeMillis())} · ${formatFullDate(System.currentTimeMillis())}",
            style = MaterialTheme.typography.bodyMedium,
            color = LocalContentColor.current.copy(alpha = 0.85f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = weatherLabelFor(current.condition),
            style = MaterialTheme.typography.titleMedium,
            color = LocalContentColor.current.copy(alpha = 0.9f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            Text(
                text = "H:${formatTemperature(weather.daily.firstOrNull()?.maxTemperature ?: current.temperature)}",
                color = LocalContentColor.current.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "L:${formatTemperature(weather.daily.firstOrNull()?.minTemperature ?: current.temperature)}",
                color = LocalContentColor.current.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Feels like ${formatTemperature(current.feelsLike)}",
                color = LocalContentColor.current.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun HourlyForecastRow(hourly: List<HourlyForecast>) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Hourly Forecast",
            style = MaterialTheme.typography.titleMedium,
            color = LocalContentColor.current,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            items(hourly.take(24)) { hour ->
                HourlyForecastItem(hour)
            }
        }
    }
}

@Composable
private fun HourlyForecastItem(hour: HourlyForecast) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = formatHour(hour.time),
            style = MaterialTheme.typography.labelSmall,
            color = LocalContentColor.current.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Icon(
            imageVector = weatherIconFor(hour.condition, hour.isDay),
            contentDescription = weatherLabelFor(hour.condition),
            tint = LocalContentColor.current,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = formatTemperature(hour.temperature),
            style = MaterialTheme.typography.bodyMedium,
            color = LocalContentColor.current,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun WeeklyForecastList(
    daily: List<com.weather.app.domain.model.DailyForecast>,
    onNavigateToDetails: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "7-Day Forecast",
                style = MaterialTheme.typography.titleMedium,
                color = LocalContentColor.current
            )
            IconButton(onClick = onNavigateToDetails) {
                Icon(Icons.Filled.ChevronRight, contentDescription = "More details", tint = LocalContentColor.current)
            }
        }
        daily.take(7).forEachIndexed { index, day ->
            val isToday = index == 0 || isSameUtcDay(day.date, System.currentTimeMillis())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDayOfWeek(day.date, isToday = isToday),
                    color = LocalContentColor.current,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.width(64.dp)
                )
                Icon(
                    imageVector = weatherIconFor(day.condition, true),
                    contentDescription = weatherLabelFor(day.condition),
                    tint = LocalContentColor.current,
                    modifier = Modifier.size(24.dp)
                )
                Row {
                    Text(
                        text = formatTemperature(day.minTemperature),
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = formatTemperature(day.maxTemperature),
                        color = LocalContentColor.current,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private val previewWeatherData = WeatherData(
    location = com.weather.app.domain.model.City(
        name = "New Delhi",
        country = "India",
        admin1 = "Delhi",
        latitude = 28.6139,
        longitude = 77.2090
    ),
    current = com.weather.app.domain.model.CurrentWeather(
        temperature = 28.5,
        feelsLike = 30.0,
        humidity = 55,
        pressure = 1012.0,
        windSpeed = 12.0,
        windDirection = 180,
        uvIndex = 5.0,
        weatherCode = 0,
        isDay = true,
        sunrise = 0L,
        sunset = 0L
    ),
    hourly = List(6) { i ->
        HourlyForecast(
            time = i * 3_600_000L,
            temperature = 27.0 + i,
            weatherCode = 0,
            precipitationProbability = 10,
            isDay = true
        )
    },
    daily = List(7) { i ->
        com.weather.app.domain.model.DailyForecast(
            date = i * 86_400_000L,
            weatherCode = 0,
            maxTemperature = 32.0,
            minTemperature = 22.0,
            sunrise = 0L,
            sunset = 0L,
            uvIndexMax = 6.0,
            precipitationProbabilityMax = 20
        )
    },
    lastUpdated = 0L
)

@Preview(name = "Light Mode (Day)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode (Night)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeScreenPreview() {
    val isDarkPreview = androidx.compose.foundation.isSystemInDarkTheme()
    val isDay = !isDarkPreview
    WeatherAppTheme {
        WeatherBackground(
            condition = previewWeatherData.current.condition,
            isDay = isDay
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColorFor(isDay)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    HomeContent(weather = previewWeatherData, onNavigateToDetails = {})
                }
            }
        }
    }
}
