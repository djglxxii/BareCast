package com.barecast.app.data.api

import com.barecast.app.data.api.dto.CurrentDto
import com.barecast.app.data.api.dto.DailyDto
import com.barecast.app.data.api.dto.GeocodingResultDto
import com.barecast.app.data.api.dto.HourlyDto
import com.barecast.app.data.api.dto.OneCallResponseDto
import com.barecast.app.data.api.dto.WeatherDescriptionDto
import com.barecast.app.domain.model.CityResult
import com.barecast.app.domain.model.CurrentWeather
import com.barecast.app.domain.model.DailyForecast
import com.barecast.app.domain.model.HourlyForecast
import com.barecast.app.domain.model.WeatherBundle
import com.barecast.app.domain.model.WeatherCondition

/**
 * Maps API DTOs to domain models
 */
object WeatherMapper {
    
    fun mapOneCallResponse(
        response: OneCallResponseDto,
        locationName: String
    ): WeatherBundle {
        val current = response.current?.let { mapCurrentWeather(it, locationName) }
            ?: throw IllegalStateException("Current weather data is missing")
        
        val hourly = response.hourly?.take(24)?.map { mapHourlyForecast(it) } ?: emptyList()
        val daily = response.daily?.take(10)?.map { mapDailyForecast(it) } ?: emptyList()
        
        val weekSummary = generateWeekSummary(daily)
        
        return WeatherBundle(
            current = current,
            hourly = hourly,
            daily = daily,
            weekSummary = weekSummary
        )
    }
    
    private fun mapCurrentWeather(dto: CurrentDto, locationName: String): CurrentWeather {
        val weatherDesc = dto.weather?.firstOrNull()
        return CurrentWeather(
            locationName = locationName,
            temperature = dto.temp,
            feelsLike = dto.feelsLike,
            condition = mapWeatherCondition(weatherDesc?.id),
            conditionDescription = weatherDesc?.description?.replaceFirstChar { it.uppercase() } ?: "Unknown",
            humidity = dto.humidity,
            windSpeed = (dto.windSpeed ?: 0.0) * 3.6, // Convert m/s to km/h
            windDirection = dto.windDeg ?: 0,
            pressure = dto.pressure,
            visibility = dto.visibility ?: 10000,
            uvIndex = dto.uvi?.toInt() ?: 0,
            sunrise = dto.sunrise ?: 0,
            sunset = dto.sunset ?: 0,
            lastUpdated = dto.dt
        )
    }
    
    private fun mapHourlyForecast(dto: HourlyDto): HourlyForecast {
        val weatherDesc = dto.weather?.firstOrNull()
        return HourlyForecast(
            time = dto.dt,
            temperature = dto.temp,
            feelsLike = dto.feelsLike,
            condition = mapWeatherCondition(weatherDesc?.id),
            conditionDescription = weatherDesc?.description?.replaceFirstChar { it.uppercase() } ?: "Unknown",
            precipProbability = ((dto.pop ?: 0.0) * 100).toInt(),
            humidity = dto.humidity,
            windSpeed = (dto.windSpeed ?: 0.0) * 3.6
        )
    }
    
    private fun mapDailyForecast(dto: DailyDto): DailyForecast {
        val weatherDesc = dto.weather?.firstOrNull()
        return DailyForecast(
            date = dto.dt,
            high = dto.temp.max,
            low = dto.temp.min,
            condition = mapWeatherCondition(weatherDesc?.id),
            conditionDescription = weatherDesc?.description?.replaceFirstChar { it.uppercase() } ?: "Unknown",
            precipProbability = ((dto.pop ?: 0.0) * 100).toInt(),
            humidity = dto.humidity,
            windSpeed = (dto.windSpeed ?: 0.0) * 3.6,
            uvIndex = dto.uvi?.toInt() ?: 0,
            sunrise = dto.sunrise ?: 0,
            sunset = dto.sunset ?: 0
        )
    }
    
    /**
     * Map OpenWeatherMap condition codes to WeatherCondition enum
     * https://openweathermap.org/weather-conditions
     */
    private fun mapWeatherCondition(conditionId: Int?): WeatherCondition {
        return when (conditionId) {
            in 200..299 -> WeatherCondition.THUNDERSTORM
            in 300..399 -> WeatherCondition.RAIN // Drizzle
            in 500..599 -> WeatherCondition.RAIN
            in 600..699 -> WeatherCondition.SNOW
            in 700..799 -> WeatherCondition.FOG // Atmosphere (mist, smoke, haze, fog, etc.)
            800 -> WeatherCondition.CLEAR
            801 -> WeatherCondition.PARTLY_CLOUDY
            in 802..804 -> WeatherCondition.CLOUDY
            else -> WeatherCondition.OTHER
        }
    }
    
    fun mapGeocodingResult(dto: GeocodingResultDto): CityResult {
        return CityResult(
            id = "${dto.lat}_${dto.lon}",
            name = dto.name,
            country = dto.country,
            state = dto.state,
            latitude = dto.lat,
            longitude = dto.lon
        )
    }
    
    /**
     * Generate a human-readable week summary based on daily forecasts
     */
    private fun generateWeekSummary(daily: List<DailyForecast>): String {
        if (daily.isEmpty()) return "No forecast data available."
        
        val avgTemp = daily.map { (it.high + it.low) / 2 }.average()
        val rainyDays = daily.filter { it.precipProbability > 30 }
        val warmestDay = daily.maxByOrNull { it.high }
        val coldestDay = daily.minByOrNull { it.low }
        
        val summaryParts = mutableListOf<String>()
        
        // Temperature trend
        if (daily.size >= 3) {
            val firstHalf = daily.take(daily.size / 2).map { it.high }.average()
            val secondHalf = daily.drop(daily.size / 2).map { it.high }.average()
            when {
                secondHalf - firstHalf > 3 -> summaryParts.add("Warming up later in the week")
                firstHalf - secondHalf > 3 -> summaryParts.add("Cooling down later in the week")
                else -> summaryParts.add("Temperatures staying relatively steady")
            }
        }
        
        // Rain chances
        if (rainyDays.isNotEmpty()) {
            val rainDescription = when {
                rainyDays.size >= daily.size / 2 -> "Chances of rain throughout the week"
                rainyDays.size == 1 -> "Possible rain on ${getDayName(rainyDays.first().date)}"
                else -> "Some rain expected mid-week"
            }
            summaryParts.add(rainDescription)
        } else {
            summaryParts.add("Mostly dry conditions expected")
        }
        
        return summaryParts.joinToString(". ") + "."
    }
    
    private fun getDayName(timestamp: Long): String {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp * 1000
        return java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(calendar.time)
    }
}
