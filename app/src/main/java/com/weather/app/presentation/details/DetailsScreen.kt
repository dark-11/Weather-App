package com.weather.app.presentation.details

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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.weather.app.domain.model.CurrentWeather
import com.weather.app.presentation.animations.WeatherBackground
import com.weather.app.presentation.components.GlassCard
import com.weather.app.presentation.components.WindIcon
import com.weather.app.presentation.home.HomeUiState
import com.weather.app.presentation.home.HomeViewModel
import com.weather.app.presentation.navigation.Screen
import com.weather.app.presentation.theme.WeatherAppTheme
import com.weather.app.presentation.theme.contentColorFor
import com.weather.app.presentation.util.formatFullDate
import com.weather.app.presentation.util.formatPercent
import com.weather.app.presentation.util.formatPressure
import com.weather.app.presentation.util.formatTemperature
import com.weather.app.presentation.util.formatTime
import com.weather.app.presentation.util.formatUvIndex
import com.weather.app.presentation.util.formatWindSpeed

@Composable
fun DetailsScreen(
    navController: NavController,
    onNavigateBack: () -> Unit
) {
    val homeViewModel: HomeViewModel = hiltViewModel(
        navController.getBackStackEntry(Screen.Home.route)
    )
    val uiState by homeViewModel.uiState.collectAsState()
    val currentCity by homeViewModel.currentCity.collectAsState()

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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = LocalContentColor.current)
                    }
                    Text(
                        text = currentCity.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = LocalContentColor.current,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                when (val state = uiState) {
                    is HomeUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LocalContentColor.current)
                    }
                    is HomeUiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = LocalContentColor.current)
                    }
                    is HomeUiState.Success -> DetailsContent(current = state.weather.current, dateLabel = formatFullDate(System.currentTimeMillis()))
                }
            }
        }
    }
}

@Composable
private fun DetailsContent(current: CurrentWeather, dateLabel: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = LocalContentColor.current.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.height(560.dp)
        ) {
            val metrics = listOf(
                MetricCardData("Feels Like", formatTemperature(current.feelsLike), Icons.Filled.WbSunny),
                MetricCardData("Humidity", formatPercent(current.humidity), Icons.Filled.Opacity),
                MetricCardData("Wind", formatWindSpeed(current.windSpeed), WindIcon),
                MetricCardData("Pressure", formatPressure(current.pressure), Icons.Filled.Compress),
                MetricCardData("UV Index", formatUvIndex(current.uvIndex), Icons.Filled.WbSunny),
                MetricCardData("Sunrise", formatTime(current.sunrise), Icons.Filled.WbTwilight),
                MetricCardData("Sunset", formatTime(current.sunset), Icons.Filled.WbTwilight)
            )
            items(metrics) { metric ->
                MetricCard(metric)
            }
        }
    }
}

private data class MetricCardData(
    val label: String,
    val value: String,
    val icon: ImageVector
)

@Composable
private fun MetricCard(data: MetricCardData) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Icon(
                imageVector = data.icon,
                contentDescription = data.label,
                tint = LocalContentColor.current,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = data.value,
                style = MaterialTheme.typography.headlineMedium,
                color = LocalContentColor.current,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = data.label,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalContentColor.current.copy(alpha = 0.8f)
            )
        }
    }
}

@Preview(name = "Light Mode (Day)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode (Night)", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailsScreenPreview() {
    val isDarkPreview = isSystemInDarkTheme()
    val current = CurrentWeather(
        temperature = 24.0,
        feelsLike = 23.0,
        humidity = 60,
        pressure = 1015.0,
        windSpeed = 14.0,
        windDirection = 220,
        uvIndex = 4.0,
        weatherCode = 3,
        isDay = !isDarkPreview,
        sunrise = 0L,
        sunset = 0L
    )
    WeatherAppTheme {
        WeatherBackground(condition = current.condition, isDay = !isDarkPreview) {
            CompositionLocalProvider(LocalContentColor provides contentColorFor(!isDarkPreview)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    DetailsContent(current = current, dateLabel = "Friday, 13 June")
                }
            }
        }
    }
}
