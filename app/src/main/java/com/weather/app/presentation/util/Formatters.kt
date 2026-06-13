package com.weather.app.presentation.util

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * All weather timestamps in this app are stored as epoch millis representing
 * the *location's local time* treated as UTC (see DateTimeUtils in the data
 * layer). Formatting must therefore also use [ZoneOffset.UTC].
 */
private fun epochToUtc(epochMillis: Long) = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC)

fun formatTemperature(value: Double): String = "${value.roundToInt()}°"

fun formatHour(epochMillis: Long): String =
    epochToUtc(epochMillis).format(DateTimeFormatter.ofPattern("h a"))

fun formatTime(epochMillis: Long): String =
    epochToUtc(epochMillis).format(DateTimeFormatter.ofPattern("h:mm a"))

fun formatDayOfWeek(epochMillis: Long, isToday: Boolean = false): String =
    if (isToday) "Today" else epochToUtc(epochMillis).format(DateTimeFormatter.ofPattern("EEE"))

fun formatFullDate(epochMillis: Long): String =
    epochToUtc(epochMillis).format(DateTimeFormatter.ofPattern("EEEE, MMM d"))

fun isSameUtcDay(epochMillisA: Long, epochMillisB: Long): Boolean =
    epochToUtc(epochMillisA).toLocalDate() == epochToUtc(epochMillisB).toLocalDate()

fun formatWindSpeed(kmh: Double): String = "${kmh.roundToInt()} km/h"

fun formatPressure(hpa: Double): String = "${hpa.roundToInt()} hPa"

fun formatPercent(value: Int): String = "$value%"

fun formatUvIndex(value: Double): String = value.roundToInt().toString()
