package com.barecast.app.data.repository

import com.barecast.app.BuildConfig
import com.barecast.app.core.NetworkError
import com.barecast.app.core.Result
import com.barecast.app.core.safeCall
import com.barecast.app.data.api.WeatherApiService
import com.barecast.app.data.api.WeatherMapper
import com.barecast.app.data.local.SettingsDataStore
import com.barecast.app.data.local.WeatherCacheSerializer
import com.barecast.app.data.local.dao.WeatherDao
import com.barecast.app.data.local.entity.WeatherCacheEntity
import com.barecast.app.data.mock.MockWeatherData
import com.barecast.app.domain.model.WeatherBundle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val weatherApiService: WeatherApiService,
    private val weatherDao: WeatherDao,
    private val settingsDataStore: SettingsDataStore
) {
    private val apiKey = BuildConfig.WEATHER_API_KEY
    
    // Use mock data if API key is not configured
    private val useMockData: Boolean
        get() = apiKey == "YOUR_API_KEY_HERE" || apiKey.isBlank()
    
    /**
     * Get weather data for coordinates, with caching
     */
    suspend fun getWeatherByCoordinates(
        lat: Double, 
        lon: Double,
        forceRefresh: Boolean = false
    ): Result<WeatherBundle> {
        // Use mock data if API key is not configured
        if (useMockData) {
            return getMockWeather(lat, lon)
        }
        
        val locationKey = "${lat}_${lon}"
        
        // Check cache first if not forcing refresh
        if (!forceRefresh) {
            val cached = getCachedWeather(locationKey)
            if (cached != null && !isCacheExpired(cached.timestamp)) {
                WeatherCacheSerializer.deserialize(cached.weatherJson)?.let {
                    return Result.Success(it)
                }
            }
        }
        
        // Check rate limiting
        val lastRefresh = settingsDataStore.lastRefreshTimestamp.first()
        val now = System.currentTimeMillis()
        if (!forceRefresh && now - lastRefresh < TimeUnit.MINUTES.toMillis(1)) {
            // If we tried to refresh less than 1 minute ago, use cache
            val cached = getCachedWeather(locationKey)
            if (cached != null) {
                WeatherCacheSerializer.deserialize(cached.weatherJson)?.let {
                    return Result.Success(it)
                }
            }
        }
        
        // Fetch from API
        return try {
            val locationName = getLocationName(lat, lon)
            val response = weatherApiService.getOneCallWeather(
                lat = lat,
                lon = lon,
                apiKey = apiKey
            )
            
            val weatherBundle = WeatherMapper.mapOneCallResponse(response, locationName)
            
            // Cache the result
            cacheWeather(locationKey, locationName, weatherBundle)
            settingsDataStore.setLastRefreshTimestamp(now)
            
            Result.Success(weatherBundle)
        } catch (e: IOException) {
            // Network error - try to return cached data
            val cached = getCachedWeather(locationKey)
            if (cached != null) {
                WeatherCacheSerializer.deserialize(cached.weatherJson)?.let {
                    return Result.Success(it)
                }
            }
            Result.Error(NetworkError.NoConnection, "No internet connection")
        } catch (e: retrofit2.HttpException) {
            Result.Error(NetworkError.HttpError(e.code(), e.message()), "Server error: ${e.code()}")
        } catch (e: Exception) {
            Result.Error(e, e.message ?: "Unknown error")
        }
    }
    
    /**
     * Get mock weather data for testing/demo
     */
    private suspend fun getMockWeather(lat: Double, lon: Double): Result<WeatherBundle> {
        // Simulate network delay
        delay(500)
        val locationName = getMockLocationName(lat, lon)
        val mockBundle = MockWeatherData.getMockWeatherBundle(locationName)
        return Result.Success(mockBundle)
    }
    
    private fun getMockLocationName(lat: Double, lon: Double): String {
        // Return a mock location name based on rough coordinates
        return when {
            lat > 35 && lat < 42 && lon < -70 && lon > -80 -> "New York"
            lat > 33 && lat < 35 && lon < -117 && lon > -119 -> "Los Angeles"
            lat > 37 && lat < 38 && lon < -121 && lon > -123 -> "San Francisco"
            lat > 51 && lat < 52 && lon < 1 && lon > -1 -> "London"
            lat > 48 && lat < 49 && lon > 2 && lon < 3 -> "Paris"
            else -> "Current Location"
        }
    }
    
    /**
     * Get location name from coordinates using reverse geocoding
     */
    private suspend fun getLocationName(lat: Double, lon: Double): String {
        return try {
            val results = weatherApiService.reverseGeocode(lat, lon, apiKey = apiKey)
            results.firstOrNull()?.name ?: "Unknown Location"
        } catch (e: Exception) {
            "Unknown Location"
        }
    }
    
    /**
     * Observe cached weather for a location
     */
    fun observeCachedWeather(lat: Double, lon: Double): Flow<WeatherBundle?> {
        val locationKey = "${lat}_${lon}"
        return weatherDao.observeWeatherCache(locationKey).map { entity ->
            entity?.let { WeatherCacheSerializer.deserialize(it.weatherJson) }
        }
    }
    
    /**
     * Get cached weather synchronously
     */
    private suspend fun getCachedWeather(locationKey: String): WeatherCacheEntity? {
        return weatherDao.getWeatherCache(locationKey)
    }
    
    /**
     * Cache weather data
     */
    private suspend fun cacheWeather(locationKey: String, locationName: String, bundle: WeatherBundle) {
        val entity = WeatherCacheEntity(
            locationKey = locationKey,
            locationName = locationName,
            weatherJson = WeatherCacheSerializer.serialize(bundle),
            timestamp = System.currentTimeMillis()
        )
        weatherDao.insertWeatherCache(entity)
    }
    
    /**
     * Check if cache is expired (older than 1 hour)
     */
    private fun isCacheExpired(timestamp: Long): Boolean {
        val cacheAge = System.currentTimeMillis() - timestamp
        return cacheAge > TimeUnit.HOURS.toMillis(1)
    }
    
    /**
     * Clear old cache entries
     */
    suspend fun clearOldCache() {
        val threshold = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24)
        weatherDao.deleteOldCache(threshold)
    }
}
