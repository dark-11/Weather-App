package com.weather.app.domain.model

/**
 * A geographic location resolved via the Open-Meteo geocoding API.
 */
data class City(
    val name: String,
    val country: String,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String = "auto",
    val isFavorite: Boolean = false
) {
    val displayName: String
        get() = if (admin1 != null && admin1 != name) "$name, $admin1, $country" else "$name, $country"
}
