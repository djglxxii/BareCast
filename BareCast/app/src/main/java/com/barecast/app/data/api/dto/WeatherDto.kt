package com.barecast.app.data.api.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * OpenWeatherMap One Call API 3.0 response DTOs
 */

@JsonClass(generateAdapter = true)
data class OneCallResponseDto(
    @Json(name = "lat") val lat: Double,
    @Json(name = "lon") val lon: Double,
    @Json(name = "timezone") val timezone: String,
    @Json(name = "timezone_offset") val timezoneOffset: Int,
    @Json(name = "current") val current: CurrentDto?,
    @Json(name = "hourly") val hourly: List<HourlyDto>?,
    @Json(name = "daily") val daily: List<DailyDto>?
)

@JsonClass(generateAdapter = true)
data class CurrentDto(
    @Json(name = "dt") val dt: Long,
    @Json(name = "sunrise") val sunrise: Long?,
    @Json(name = "sunset") val sunset: Long?,
    @Json(name = "temp") val temp: Double,
    @Json(name = "feels_like") val feelsLike: Double,
    @Json(name = "pressure") val pressure: Int,
    @Json(name = "humidity") val humidity: Int,
    @Json(name = "dew_point") val dewPoint: Double?,
    @Json(name = "uvi") val uvi: Double?,
    @Json(name = "clouds") val clouds: Int?,
    @Json(name = "visibility") val visibility: Int?,
    @Json(name = "wind_speed") val windSpeed: Double?,
    @Json(name = "wind_deg") val windDeg: Int?,
    @Json(name = "weather") val weather: List<WeatherDescriptionDto>?
)

@JsonClass(generateAdapter = true)
data class HourlyDto(
    @Json(name = "dt") val dt: Long,
    @Json(name = "temp") val temp: Double,
    @Json(name = "feels_like") val feelsLike: Double,
    @Json(name = "pressure") val pressure: Int?,
    @Json(name = "humidity") val humidity: Int,
    @Json(name = "dew_point") val dewPoint: Double?,
    @Json(name = "uvi") val uvi: Double?,
    @Json(name = "clouds") val clouds: Int?,
    @Json(name = "visibility") val visibility: Int?,
    @Json(name = "wind_speed") val windSpeed: Double?,
    @Json(name = "wind_deg") val windDeg: Int?,
    @Json(name = "wind_gust") val windGust: Double?,
    @Json(name = "weather") val weather: List<WeatherDescriptionDto>?,
    @Json(name = "pop") val pop: Double?
)

@JsonClass(generateAdapter = true)
data class DailyDto(
    @Json(name = "dt") val dt: Long,
    @Json(name = "sunrise") val sunrise: Long?,
    @Json(name = "sunset") val sunset: Long?,
    @Json(name = "moonrise") val moonrise: Long?,
    @Json(name = "moonset") val moonset: Long?,
    @Json(name = "moon_phase") val moonPhase: Double?,
    @Json(name = "summary") val summary: String?,
    @Json(name = "temp") val temp: TempDto,
    @Json(name = "feels_like") val feelsLike: FeelsLikeDto?,
    @Json(name = "pressure") val pressure: Int?,
    @Json(name = "humidity") val humidity: Int,
    @Json(name = "dew_point") val dewPoint: Double?,
    @Json(name = "wind_speed") val windSpeed: Double?,
    @Json(name = "wind_deg") val windDeg: Int?,
    @Json(name = "wind_gust") val windGust: Double?,
    @Json(name = "weather") val weather: List<WeatherDescriptionDto>?,
    @Json(name = "clouds") val clouds: Int?,
    @Json(name = "pop") val pop: Double?,
    @Json(name = "rain") val rain: Double?,
    @Json(name = "snow") val snow: Double?,
    @Json(name = "uvi") val uvi: Double?
)

@JsonClass(generateAdapter = true)
data class TempDto(
    @Json(name = "day") val day: Double,
    @Json(name = "min") val min: Double,
    @Json(name = "max") val max: Double,
    @Json(name = "night") val night: Double,
    @Json(name = "eve") val eve: Double,
    @Json(name = "morn") val morn: Double
)

@JsonClass(generateAdapter = true)
data class FeelsLikeDto(
    @Json(name = "day") val day: Double,
    @Json(name = "night") val night: Double,
    @Json(name = "eve") val eve: Double,
    @Json(name = "morn") val morn: Double
)

@JsonClass(generateAdapter = true)
data class WeatherDescriptionDto(
    @Json(name = "id") val id: Int,
    @Json(name = "main") val main: String,
    @Json(name = "description") val description: String,
    @Json(name = "icon") val icon: String
)

/**
 * Geocoding API response
 */
@JsonClass(generateAdapter = true)
data class GeocodingResultDto(
    @Json(name = "name") val name: String,
    @Json(name = "local_names") val localNames: Map<String, String>?,
    @Json(name = "lat") val lat: Double,
    @Json(name = "lon") val lon: Double,
    @Json(name = "country") val country: String,
    @Json(name = "state") val state: String?
)

/**
 * Reverse geocoding response
 */
@JsonClass(generateAdapter = true)
data class ReverseGeocodingResultDto(
    @Json(name = "name") val name: String,
    @Json(name = "local_names") val localNames: Map<String, String>?,
    @Json(name = "lat") val lat: Double,
    @Json(name = "lon") val lon: Double,
    @Json(name = "country") val country: String,
    @Json(name = "state") val state: String?
)
