package com.barecast.app.data.mock

import com.barecast.app.domain.model.CityResult
import com.barecast.app.domain.model.CurrentWeather
import com.barecast.app.domain.model.DailyForecast
import com.barecast.app.domain.model.HourlyForecast
import com.barecast.app.domain.model.WeatherBundle
import com.barecast.app.domain.model.WeatherCondition
import java.util.Calendar

/**
 * Provides mock weather data for testing and demo purposes
 */
object MockWeatherData {
    
    private val conditions = listOf(
        WeatherCondition.CLEAR,
        WeatherCondition.PARTLY_CLOUDY,
        WeatherCondition.CLOUDY,
        WeatherCondition.RAIN
    )
    
    private val conditionDescriptions = mapOf(
        WeatherCondition.CLEAR to "Clear sky",
        WeatherCondition.PARTLY_CLOUDY to "Partly cloudy",
        WeatherCondition.CLOUDY to "Overcast clouds",
        WeatherCondition.RAIN to "Light rain",
        WeatherCondition.THUNDERSTORM to "Thunderstorm",
        WeatherCondition.SNOW to "Light snow",
        WeatherCondition.FOG to "Foggy",
        WeatherCondition.OTHER to "Unknown"
    )
    
    fun getMockWeatherBundle(locationName: String = "San Francisco"): WeatherBundle {
        val now = System.currentTimeMillis() / 1000
        val calendar = Calendar.getInstance()
        
        // Generate hourly forecasts for the next 24 hours
        val hourlyForecasts = (0 until 24).map { hour ->
            val time = now + (hour * 3600)
            val baseTemp = 18.0 + (Math.sin((hour - 6) * Math.PI / 12) * 8) // Varies 10-26°C
            val condition = if (hour in 6..18) conditions.random() else WeatherCondition.CLEAR
            
            HourlyForecast(
                time = time,
                temperature = baseTemp + (Math.random() * 2 - 1),
                feelsLike = baseTemp + (Math.random() * 2 - 1),
                condition = condition,
                conditionDescription = conditionDescriptions[condition] ?: "Unknown",
                precipProbability = if (condition == WeatherCondition.RAIN) (30..80).random() else (0..20).random(),
                humidity = (40..80).random(),
                windSpeed = (5..25).random().toDouble()
            )
        }
        
        // Generate daily forecasts for the next 10 days
        val dailyForecasts = (0 until 10).map { day ->
            calendar.timeInMillis = System.currentTimeMillis()
            calendar.add(Calendar.DAY_OF_YEAR, day)
            calendar.set(Calendar.HOUR_OF_DAY, 12)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            
            val dayTime = calendar.timeInMillis / 1000
            val condition = conditions.random()
            val baseHigh = 20.0 + (Math.random() * 10)
            
            DailyForecast(
                date = dayTime,
                high = baseHigh,
                low = baseHigh - (5 + Math.random() * 5),
                condition = condition,
                conditionDescription = conditionDescriptions[condition] ?: "Unknown",
                precipProbability = if (condition == WeatherCondition.RAIN) (40..90).random() else (0..30).random(),
                humidity = (40..75).random(),
                windSpeed = (8..30).random().toDouble(),
                uvIndex = (2..9).random(),
                sunrise = dayTime - 6 * 3600,
                sunset = dayTime + 6 * 3600
            )
        }
        
        // Current weather
        val currentCondition = conditions.random()
        val currentWeather = CurrentWeather(
            locationName = locationName,
            temperature = 22.0 + (Math.random() * 4 - 2),
            feelsLike = 21.0 + (Math.random() * 4 - 2),
            condition = currentCondition,
            conditionDescription = conditionDescriptions[currentCondition] ?: "Unknown",
            humidity = (45..70).random(),
            windSpeed = (10..25).random().toDouble(),
            windDirection = (0..360).random(),
            pressure = (1010..1025).random(),
            visibility = (8000..10000).random(),
            uvIndex = (3..7).random(),
            sunrise = now - (now % 86400) + 6 * 3600,
            sunset = now - (now % 86400) + 18 * 3600,
            lastUpdated = now
        )
        
        val weekSummary = generateMockSummary(dailyForecasts)
        
        return WeatherBundle(
            current = currentWeather,
            hourly = hourlyForecasts,
            daily = dailyForecasts,
            weekSummary = weekSummary
        )
    }
    
    private fun generateMockSummary(daily: List<DailyForecast>): String {
        val rainyDays = daily.count { it.condition == WeatherCondition.RAIN }
        val avgHigh = daily.map { it.high }.average()
        
        return when {
            rainyDays >= 4 -> "Expect a wet week with multiple chances of rain. Keep an umbrella handy."
            rainyDays >= 2 -> "Mixed conditions this week with some rain expected. Temperatures averaging around ${avgHigh.toInt()}°."
            avgHigh > 25 -> "Warm and mostly dry conditions ahead. Great weather for outdoor activities."
            else -> "Pleasant conditions expected throughout the week. Temperatures staying mild."
        }
    }
    
    fun getMockCityResults(query: String): List<CityResult> {
        val cities = listOf(
            CityResult("1", "San Francisco", "US", "California", 37.7749, -122.4194),
            CityResult("2", "Los Angeles", "US", "California", 34.0522, -118.2437),
            CityResult("3", "New York", "US", "New York", 40.7128, -74.0060),
            CityResult("4", "London", "GB", "England", 51.5074, -0.1278),
            CityResult("5", "Paris", "FR", "Île-de-France", 48.8566, 2.3522),
            CityResult("6", "Tokyo", "JP", null, 35.6762, 139.6503),
            CityResult("7", "Sydney", "AU", "New South Wales", -33.8688, 151.2093),
            CityResult("8", "Berlin", "DE", null, 52.5200, 13.4050),
            CityResult("9", "Toronto", "CA", "Ontario", 43.6532, -79.3832),
            CityResult("10", "Singapore", "SG", null, 1.3521, 103.8198)
        )
        
        return cities.filter { 
            it.name.contains(query, ignoreCase = true) ||
            it.country.contains(query, ignoreCase = true) ||
            it.state?.contains(query, ignoreCase = true) == true
        }
    }
}
