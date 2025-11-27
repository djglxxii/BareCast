package com.barecast.app.domain.model

/**
 * Temperature unit preference
 */
enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

/**
 * Wind speed unit preference
 */
enum class WindUnit {
    KMH,
    MPH
}

/**
 * Time format preference
 */
enum class TimeFormat {
    HOUR_12,
    HOUR_24
}

/**
 * Theme mode preference
 */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

/**
 * App settings
 */
data class AppSettings(
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windUnit: WindUnit = WindUnit.KMH,
    val timeFormat: TimeFormat = TimeFormat.HOUR_24,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedLocationId: Long? = null,
    val useCurrentLocation: Boolean = true
)

/**
 * Extension functions for unit conversion
 */
fun Double.toFahrenheit(): Double = (this * 9 / 5) + 32
fun Double.toCelsius(): Double = (this - 32) * 5 / 9
fun Double.toMph(): Double = this * 0.621371
fun Double.toKmh(): Double = this / 0.621371

fun Double.formatTemperature(unit: TemperatureUnit): String {
    val temp = when (unit) {
        TemperatureUnit.CELSIUS -> this
        TemperatureUnit.FAHRENHEIT -> this.toFahrenheit()
    }
    return "${temp.toInt()}°"
}

fun Double.formatWindSpeed(unit: WindUnit): String {
    val speed = when (unit) {
        WindUnit.KMH -> this
        WindUnit.MPH -> this.toMph()
    }
    val unitStr = when (unit) {
        WindUnit.KMH -> "km/h"
        WindUnit.MPH -> "mph"
    }
    return "${speed.toInt()} $unitStr"
}
