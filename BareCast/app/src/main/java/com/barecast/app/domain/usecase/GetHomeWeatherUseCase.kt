package com.barecast.app.domain.usecase

import com.barecast.app.core.Result
import com.barecast.app.data.local.SettingsDataStore
import com.barecast.app.data.repository.LocationRepository
import com.barecast.app.data.repository.WeatherRepository
import com.barecast.app.domain.model.Coordinates
import com.barecast.app.domain.model.LocationResult
import com.barecast.app.domain.model.WeatherBundle
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Use case for getting weather data for the home screen
 */
class GetHomeWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository,
    private val settingsDataStore: SettingsDataStore
) {
    
    /**
     * Get weather for the active location (current or selected)
     */
    suspend fun execute(forceRefresh: Boolean = false): HomeWeatherResult {
        val settings = settingsDataStore.settings.first()
        
        return if (settings.useCurrentLocation) {
            // Try to get current location
            when (val locationResult = locationRepository.getCurrentLocation()) {
                is LocationResult.Success -> {
                    val coords = locationResult.coordinates
                    when (val weatherResult = weatherRepository.getWeatherByCoordinates(
                        coords.latitude,
                        coords.longitude,
                        forceRefresh
                    )) {
                        is Result.Success -> HomeWeatherResult.Success(
                            weatherResult.data,
                            coords,
                            isCurrentLocation = true
                        )
                        is Result.Error -> HomeWeatherResult.Error(
                            weatherResult.message ?: "Failed to load weather"
                        )
                        is Result.Loading -> HomeWeatherResult.Loading
                    }
                }
                is LocationResult.PermissionDenied -> {
                    // Fall back to saved location if available
                    getWeatherForSavedLocation(settings.selectedLocationId, forceRefresh)
                        ?: HomeWeatherResult.LocationPermissionRequired
                }
                is LocationResult.LocationDisabled -> {
                    getWeatherForSavedLocation(settings.selectedLocationId, forceRefresh)
                        ?: HomeWeatherResult.LocationDisabled
                }
                is LocationResult.Error -> {
                    getWeatherForSavedLocation(settings.selectedLocationId, forceRefresh)
                        ?: HomeWeatherResult.Error(locationResult.message)
                }
            }
        } else {
            // Use selected/saved location
            getWeatherForSavedLocation(settings.selectedLocationId, forceRefresh)
                ?: HomeWeatherResult.NoLocationSelected
        }
    }
    
    private suspend fun getWeatherForSavedLocation(
        locationId: Long?,
        forceRefresh: Boolean
    ): HomeWeatherResult? {
        val location = if (locationId != null) {
            locationRepository.getLocationById(locationId)
        } else {
            locationRepository.observeDefaultLocation().first()
        }
        
        return location?.let {
            val coords = Coordinates(it.latitude, it.longitude)
            when (val result = weatherRepository.getWeatherByCoordinates(
                it.latitude,
                it.longitude,
                forceRefresh
            )) {
                is Result.Success -> HomeWeatherResult.Success(
                    result.data.copy(
                        current = result.data.current.copy(locationName = it.name)
                    ),
                    coords,
                    isCurrentLocation = false
                )
                is Result.Error -> HomeWeatherResult.Error(
                    result.message ?: "Failed to load weather"
                )
                is Result.Loading -> HomeWeatherResult.Loading
            }
        }
    }
}

sealed class HomeWeatherResult {
    data class Success(
        val weather: WeatherBundle,
        val coordinates: Coordinates,
        val isCurrentLocation: Boolean
    ) : HomeWeatherResult()
    data class Error(val message: String) : HomeWeatherResult()
    object Loading : HomeWeatherResult()
    object LocationPermissionRequired : HomeWeatherResult()
    object LocationDisabled : HomeWeatherResult()
    object NoLocationSelected : HomeWeatherResult()
}
