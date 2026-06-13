package com.weather.app.data.mappers

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Open-Meteo returns ISO-8601 local timestamps without an offset (e.g.
 * "2024-06-13T14:00") when `timezone=auto` is used. We treat these as UTC
 * throughout the app so that epoch millis preserve the location's local
 * wall-clock time regardless of the device's own timezone, as long as
 * formatting also uses [ZoneOffset.UTC].
 */
object DateTimeUtils {

    fun parseLocalDateTimeToEpochMillis(value: String): Long {
        val dateTime = if (value.length == 10) {
            LocalDate.parse(value, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay()
        } else {
            LocalDateTime.parse(value, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        }
        return dateTime.toInstant(ZoneOffset.UTC).toEpochMilli()
    }
}
