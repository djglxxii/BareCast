package com.barecast.app.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.barecast.app.BuildConfig
import com.barecast.app.core.Constants
import com.barecast.app.core.Result
import com.barecast.app.data.api.WeatherApiService
import com.barecast.app.data.api.WeatherMapper
import com.barecast.app.data.local.SettingsDataStore
import com.barecast.app.data.local.dao.LocationDao
import com.barecast.app.data.local.entity.SavedLocationEntity
import com.barecast.app.data.mock.MockWeatherData
import com.barecast.app.domain.model.CityResult
import com.barecast.app.domain.model.Coordinates
import com.barecast.app.domain.model.LocationResult
import com.barecast.app.domain.model.SavedLocation
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class LocationRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient,
    private val weatherApiService: WeatherApiService,
    private val locationDao: LocationDao,
    private val settingsDataStore: SettingsDataStore
) {
    private val apiKey = BuildConfig.WEATHER_API_KEY
    
    // Use mock data if API key is not configured
    private val useMockData: Boolean
        get() = apiKey == "YOUR_API_KEY_HERE" || apiKey.isBlank()
    
    /**
     * Check if location permission is granted
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if location services are enabled
     */
    fun isLocationEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }
    
    /**
     * Get current device location
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult {
        if (!hasLocationPermission()) {
            return LocationResult.PermissionDenied
        }
        
        if (!isLocationEnabled()) {
            return LocationResult.LocationDisabled
        }
        
        return withTimeoutOrNull(Constants.LOCATION_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val cancellationTokenSource = CancellationTokenSource()
                
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    cancellationTokenSource.token
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(
                            LocationResult.Success(
                                Coordinates(location.latitude, location.longitude)
                            )
                        )
                    } else {
                        // Try to get last known location
                        fusedLocationClient.lastLocation.addOnSuccessListener { lastLocation ->
                            if (lastLocation != null) {
                                continuation.resume(
                                    LocationResult.Success(
                                        Coordinates(lastLocation.latitude, lastLocation.longitude)
                                    )
                                )
                            } else {
                                continuation.resume(
                                    LocationResult.Error("Unable to determine location")
                                )
                            }
                        }.addOnFailureListener { e ->
                            continuation.resume(
                                LocationResult.Error(e.message ?: "Location error")
                            )
                        }
                    }
                }.addOnFailureListener { e ->
                    continuation.resume(
                        LocationResult.Error(e.message ?: "Location error")
                    )
                }
                
                continuation.invokeOnCancellation {
                    cancellationTokenSource.cancel()
                }
            }
        } ?: LocationResult.Error("Location request timed out")
    }
    
    /**
     * Search for cities by query
     */
    suspend fun searchCity(query: String): Result<List<CityResult>> {
        // Use mock data if API key is not configured
        if (useMockData) {
            delay(300) // Simulate network delay
            return Result.Success(MockWeatherData.getMockCityResults(query))
        }
        
        return try {
            val results = weatherApiService.searchCity(
                query = query,
                apiKey = apiKey
            )
            Result.Success(results.map { WeatherMapper.mapGeocodingResult(it) })
        } catch (e: Exception) {
            Result.Error(e, e.message)
        }
    }
    
    /**
     * Get all saved locations
     */
    fun getSavedLocations(): Flow<List<SavedLocation>> {
        return locationDao.getAllLocations().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    /**
     * Get default saved location
     */
    fun observeDefaultLocation(): Flow<SavedLocation?> {
        return locationDao.observeDefaultLocation().map { it?.toDomain() }
    }
    
    /**
     * Get saved location by ID
     */
    suspend fun getLocationById(id: Long): SavedLocation? {
        return locationDao.getLocationById(id)?.toDomain()
    }
    
    /**
     * Save a new location
     */
    suspend fun saveLocation(location: SavedLocation): Long {
        val entity = SavedLocationEntity(
            id = location.id,
            name = location.name,
            country = location.country,
            latitude = location.latitude,
            longitude = location.longitude,
            isDefault = location.isDefault
        )
        
        if (location.isDefault) {
            locationDao.clearDefaultLocation()
        }
        
        return locationDao.insertLocation(entity)
    }
    
    /**
     * Delete a saved location
     */
    suspend fun deleteLocation(id: Long) {
        locationDao.deleteLocationById(id)
    }
    
    /**
     * Set a location as default
     */
    suspend fun setDefaultLocation(id: Long) {
        locationDao.clearDefaultLocation()
        locationDao.setDefaultLocation(id)
    }
    
    /**
     * Update settings to use current location
     */
    suspend fun setUseCurrentLocation(use: Boolean) {
        settingsDataStore.setUseCurrentLocation(use)
    }
    
    /**
     * Update selected location ID
     */
    suspend fun setSelectedLocation(locationId: Long?) {
        settingsDataStore.setSelectedLocation(locationId)
    }
    
    private fun SavedLocationEntity.toDomain(): SavedLocation {
        return SavedLocation(
            id = id,
            name = name,
            country = country,
            latitude = latitude,
            longitude = longitude,
            isDefault = isDefault
        )
    }
}
