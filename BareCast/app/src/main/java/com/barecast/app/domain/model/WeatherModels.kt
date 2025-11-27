package com.barecast.app.domain.model

/**
 * Weather conditions enum
 */
enum class WeatherCondition {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    RAIN,
    THUNDERSTORM,
    SNOW,
    FOG,
    OTHER
}

/**
 * Current weather data
 */
data class CurrentWeather(
    val locationName: String,
    val temperature: Double,
    val feelsLike: Double,
    val condition: WeatherCondition,
    val conditionDescription: String,
    val humidity: Int,
    val windSpeed: Double,
    val windDirection: Int,
    val pressure: Int,
    val visibility: Int,
    val uvIndex: Int,
    val sunrise: Long,
    val sunset: Long,
    val lastUpdated: Long
)

/**
 * Hourly forecast data point
 */
data class HourlyForecast(
    val time: Long,
    val temperature: Double,
    val feelsLike: Double,
    val condition: WeatherCondition,
    val conditionDescription: String,
    val precipProbability: Int,
    val humidity: Int,
    val windSpeed: Double
)

/**
 * Daily forecast data
 */
data class DailyForecast(
    val date: Long,
    val high: Double,
    val low: Double,
    val condition: WeatherCondition,
    val conditionDescription: String,
    val precipProbability: Int,
    val humidity: Int,
    val windSpeed: Double,
    val uvIndex: Int,
    val sunrise: Long,
    val sunset: Long,
    val hourlyDetails: List<HourlyForecast> = emptyList()
)

/**
 * Complete weather bundle for a location
 */
data class WeatherBundle(
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val weekSummary: String
)

/**
 * Location coordinates
 */
data class Coordinates(
    val latitude: Double,
    val longitude: Double
)

/**
 * Saved location
 */
data class SavedLocation(
    val id: Long = 0,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false
)

/**
 * City search result
 */
data class CityResult(
    val id: String,
    val name: String,
    val country: String,
    val state: String?,
    val latitude: Double,
    val longitude: Double
)

/**
 * Location result wrapper
 */
sealed class LocationResult {
    data class Success(val coordinates: Coordinates) : LocationResult()
    data class Error(val message: String) : LocationResult()
    object PermissionDenied : LocationResult()
    object LocationDisabled : LocationResult()
}
