package com.weather.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = SkyBlue,
    secondary = SunOrange,
    tertiary = CloudGray,
    background = DeepBlue,
    surface = DeepBlue,
    onPrimary = OnDarkSurface,
    onBackground = OnDarkSurface,
    onSurface = OnDarkSurface
)

private val DarkColors = darkColorScheme(
    primary = SkyBlue,
    secondary = SunOrange,
    tertiary = CloudGray,
    background = NightIndigo,
    surface = NightIndigo,
    onPrimary = OnDarkSurface,
    onBackground = OnDarkSurface,
    onSurface = OnDarkSurface
)

@Composable
fun WeatherAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
