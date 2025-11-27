package com.barecast.app.data.local

import com.barecast.app.domain.model.CurrentWeather
import com.barecast.app.domain.model.DailyForecast
import com.barecast.app.domain.model.HourlyForecast
import com.barecast.app.domain.model.WeatherBundle
import com.barecast.app.domain.model.WeatherCondition
import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializer for caching WeatherBundle to/from JSON
 */
object WeatherCacheSerializer {
    
    fun serialize(bundle: WeatherBundle): String {
        val json = JSONObject()
        json.put("current", serializeCurrent(bundle.current))
        json.put("hourly", serializeHourlyList(bundle.hourly))
        json.put("daily", serializeDailyList(bundle.daily))
        json.put("weekSummary", bundle.weekSummary)
        return json.toString()
    }
    
    fun deserialize(jsonString: String): WeatherBundle? {
        return try {
            val json = JSONObject(jsonString)
            WeatherBundle(
                current = deserializeCurrent(json.getJSONObject("current")),
                hourly = deserializeHourlyList(json.getJSONArray("hourly")),
                daily = deserializeDailyList(json.getJSONArray("daily")),
                weekSummary = json.getString("weekSummary")
            )
        } catch (e: Exception) {
            null
        }
    }
    
    private fun serializeCurrent(current: CurrentWeather): JSONObject {
        return JSONObject().apply {
            put("locationName", current.locationName)
            put("temperature", current.temperature)
            put("feelsLike", current.feelsLike)
            put("condition", current.condition.name)
            put("conditionDescription", current.conditionDescription)
            put("humidity", current.humidity)
            put("windSpeed", current.windSpeed)
            put("windDirection", current.windDirection)
            put("pressure", current.pressure)
            put("visibility", current.visibility)
            put("uvIndex", current.uvIndex)
            put("sunrise", current.sunrise)
            put("sunset", current.sunset)
            put("lastUpdated", current.lastUpdated)
        }
    }
    
    private fun deserializeCurrent(json: JSONObject): CurrentWeather {
        return CurrentWeather(
            locationName = json.getString("locationName"),
            temperature = json.getDouble("temperature"),
            feelsLike = json.getDouble("feelsLike"),
            condition = WeatherCondition.valueOf(json.getString("condition")),
            conditionDescription = json.getString("conditionDescription"),
            humidity = json.getInt("humidity"),
            windSpeed = json.getDouble("windSpeed"),
            windDirection = json.getInt("windDirection"),
            pressure = json.getInt("pressure"),
            visibility = json.getInt("visibility"),
            uvIndex = json.getInt("uvIndex"),
            sunrise = json.getLong("sunrise"),
            sunset = json.getLong("sunset"),
            lastUpdated = json.getLong("lastUpdated")
        )
    }
    
    private fun serializeHourlyList(hourly: List<HourlyForecast>): JSONArray {
        return JSONArray().apply {
            hourly.forEach { item ->
                put(JSONObject().apply {
                    put("time", item.time)
                    put("temperature", item.temperature)
                    put("feelsLike", item.feelsLike)
                    put("condition", item.condition.name)
                    put("conditionDescription", item.conditionDescription)
                    put("precipProbability", item.precipProbability)
                    put("humidity", item.humidity)
                    put("windSpeed", item.windSpeed)
                })
            }
        }
    }
    
    private fun deserializeHourlyList(json: JSONArray): List<HourlyForecast> {
        return (0 until json.length()).map { i ->
            val item = json.getJSONObject(i)
            HourlyForecast(
                time = item.getLong("time"),
                temperature = item.getDouble("temperature"),
                feelsLike = item.getDouble("feelsLike"),
                condition = WeatherCondition.valueOf(item.getString("condition")),
                conditionDescription = item.getString("conditionDescription"),
                precipProbability = item.getInt("precipProbability"),
                humidity = item.getInt("humidity"),
                windSpeed = item.getDouble("windSpeed")
            )
        }
    }
    
    private fun serializeDailyList(daily: List<DailyForecast>): JSONArray {
        return JSONArray().apply {
            daily.forEach { item ->
                put(JSONObject().apply {
                    put("date", item.date)
                    put("high", item.high)
                    put("low", item.low)
                    put("condition", item.condition.name)
                    put("conditionDescription", item.conditionDescription)
                    put("precipProbability", item.precipProbability)
                    put("humidity", item.humidity)
                    put("windSpeed", item.windSpeed)
                    put("uvIndex", item.uvIndex)
                    put("sunrise", item.sunrise)
                    put("sunset", item.sunset)
                })
            }
        }
    }
    
    private fun deserializeDailyList(json: JSONArray): List<DailyForecast> {
        return (0 until json.length()).map { i ->
            val item = json.getJSONObject(i)
            DailyForecast(
                date = item.getLong("date"),
                high = item.getDouble("high"),
                low = item.getDouble("low"),
                condition = WeatherCondition.valueOf(item.getString("condition")),
                conditionDescription = item.getString("conditionDescription"),
                precipProbability = item.getInt("precipProbability"),
                humidity = item.getInt("humidity"),
                windSpeed = item.getDouble("windSpeed"),
                uvIndex = item.getInt("uvIndex"),
                sunrise = item.getLong("sunrise"),
                sunset = item.getLong("sunset")
            )
        }
    }
}
