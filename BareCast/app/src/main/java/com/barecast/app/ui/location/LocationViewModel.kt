package com.barecast.app.ui.location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barecast.app.core.Result
import com.barecast.app.domain.model.CityResult
import com.barecast.app.domain.model.SavedLocation
import com.barecast.app.domain.usecase.ManageLocationsUseCase
import com.barecast.app.domain.usecase.SearchLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val searchLocationUseCase: SearchLocationUseCase,
    private val manageLocationsUseCase: ManageLocationsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()
    
    private var searchJob: Job? = null
    
    init {
        observeSavedLocations()
        checkLocationPermission()
    }
    
    private fun observeSavedLocations() {
        viewModelScope.launch {
            manageLocationsUseCase.getSavedLocations().collect { locations ->
                _uiState.update { it.copy(savedLocations = locations) }
            }
        }
    }
    
    private fun checkLocationPermission() {
        val hasPermission = manageLocationsUseCase.hasLocationPermission()
        val isEnabled = manageLocationsUseCase.isLocationEnabled()
        _uiState.update { 
            it.copy(
                hasLocationPermission = hasPermission,
                isLocationEnabled = isEnabled
            )
        }
    }
    
    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (query.length >= 2) {
                delay(300) // Debounce
                _uiState.update { it.copy(isSearching = true) }
                
                when (val result = searchLocationUseCase.execute(query)) {
                    is Result.Success -> {
                        _uiState.update { 
                            it.copy(
                                searchResults = result.data,
                                isSearching = false,
                                searchError = null
                            )
                        }
                    }
                    is Result.Error -> {
                        _uiState.update { 
                            it.copy(
                                searchResults = emptyList(),
                                isSearching = false,
                                searchError = result.message
                            )
                        }
                    }
                    is Result.Loading -> {
                        _uiState.update { it.copy(isSearching = true) }
                    }
                }
            } else {
                _uiState.update { 
                    it.copy(
                        searchResults = emptyList(),
                        isSearching = false
                    )
                }
            }
        }
    }
    
    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { 
            it.copy(
                searchQuery = "",
                searchResults = emptyList(),
                isSearching = false
            )
        }
    }
    
    fun saveAndSelectLocation(cityResult: CityResult, onComplete: () -> Unit) {
        viewModelScope.launch {
            val locationId = manageLocationsUseCase.saveLocation(cityResult)
            manageLocationsUseCase.selectLocation(locationId)
            clearSearch()
            onComplete()
        }
    }
    
    fun selectSavedLocation(location: SavedLocation, onComplete: () -> Unit) {
        viewModelScope.launch {
            manageLocationsUseCase.selectLocation(location.id)
            onComplete()
        }
    }
    
    fun useCurrentLocation(onComplete: () -> Unit) {
        viewModelScope.launch {
            manageLocationsUseCase.useCurrentLocation()
            onComplete()
        }
    }
    
    fun deleteLocation(location: SavedLocation) {
        viewModelScope.launch {
            manageLocationsUseCase.deleteLocation(location.id)
        }
    }
    
    fun setDefaultLocation(location: SavedLocation) {
        viewModelScope.launch {
            manageLocationsUseCase.setDefaultLocation(location.id)
        }
    }
    
    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasLocationPermission = granted) }
    }
}

data class LocationUiState(
    val searchQuery: String = "",
    val searchResults: List<CityResult> = emptyList(),
    val savedLocations: List<SavedLocation> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null,
    val hasLocationPermission: Boolean = false,
    val isLocationEnabled: Boolean = false
)
