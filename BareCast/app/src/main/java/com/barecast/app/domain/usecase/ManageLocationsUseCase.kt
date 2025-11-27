package com.barecast.app.domain.usecase

import com.barecast.app.data.repository.LocationRepository
import com.barecast.app.domain.model.CityResult
import com.barecast.app.domain.model.SavedLocation
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for managing saved locations
 */
class ManageLocationsUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    /**
     * Get all saved locations
     */
    fun getSavedLocations(): Flow<List<SavedLocation>> {
        return locationRepository.getSavedLocations()
    }
    
    /**
     * Save a city search result as a location
     */
    suspend fun saveLocation(cityResult: CityResult, setAsDefault: Boolean = false): Long {
        val location = SavedLocation(
            name = cityResult.name,
            country = cityResult.country,
            latitude = cityResult.latitude,
            longitude = cityResult.longitude,
            isDefault = setAsDefault
        )
        return locationRepository.saveLocation(location)
    }
    
    /**
     * Delete a saved location
     */
    suspend fun deleteLocation(id: Long) {
        locationRepository.deleteLocation(id)
    }
    
    /**
     * Set a location as default
     */
    suspend fun setDefaultLocation(id: Long) {
        locationRepository.setDefaultLocation(id)
    }
    
    /**
     * Select a location for weather display
     */
    suspend fun selectLocation(locationId: Long) {
        locationRepository.setSelectedLocation(locationId)
        locationRepository.setUseCurrentLocation(false)
    }
    
    /**
     * Switch to using current location
     */
    suspend fun useCurrentLocation() {
        locationRepository.setUseCurrentLocation(true)
        locationRepository.setSelectedLocation(null)
    }
    
    /**
     * Check if location permission is available
     */
    fun hasLocationPermission(): Boolean {
        return locationRepository.hasLocationPermission()
    }
    
    /**
     * Check if location services are enabled
     */
    fun isLocationEnabled(): Boolean {
        return locationRepository.isLocationEnabled()
    }
}
