package com.barecast.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barecast.app.data.local.SettingsDataStore
import com.barecast.app.domain.model.AppSettings
import com.barecast.app.domain.model.Coordinates
import com.barecast.app.domain.model.CurrentWeather
import com.barecast.app.domain.model.DailyForecast
import com.barecast.app.domain.model.HourlyForecast
import com.barecast.app.domain.usecase.GetHomeWeatherUseCase
import com.barecast.app.domain.usecase.HomeWeatherResult
import com.barecast.app.domain.usecase.ManageLocationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeWeatherUseCase: GetHomeWeatherUseCase,
    private val manageLocationsUseCase: ManageLocationsUseCase,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()
    
    init {
        observeSettings()
        loadWeather()
    }
    
    private fun observeSettings() {
        viewModelScope.launch {
            settingsDataStore.settings.collect { settings ->
                _settings.value = settings
            }
        }
    }
    
    fun loadWeather(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            when (val result = getHomeWeatherUseCase.execute(forceRefresh)) {
                is HomeWeatherResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            currentWeather = result.weather.current,
                            hourly = result.weather.hourly,
                            daily = result.weather.daily,
                            weekSummary = result.weather.weekSummary,
                            coordinates = result.coordinates,
                            isCurrentLocation = result.isCurrentLocation,
                            showPermissionsWarning = false,
                            showLocationDisabledWarning = false
                        )
                    }
                }
                is HomeWeatherResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
                HomeWeatherResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
                HomeWeatherResult.LocationPermissionRequired -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            showPermissionsWarning = true,
                            errorMessage = null
                        )
                    }
                }
                HomeWeatherResult.LocationDisabled -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            showLocationDisabledWarning = true,
                            errorMessage = null
                        )
                    }
                }
                HomeWeatherResult.NoLocationSelected -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            showNoLocationWarning = true,
                            errorMessage = null
                        )
                    }
                }
            }
        }
    }
    
    fun refresh() {
        loadWeather(forceRefresh = true)
    }
    
    fun onPermissionGranted() {
        _uiState.update { it.copy(showPermissionsWarning = false) }
        loadWeather()
    }
    
    fun onPermissionDenied() {
        viewModelScope.launch {
            manageLocationsUseCase.useCurrentLocation()
            _uiState.update { it.copy(showPermissionsWarning = true) }
        }
    }
    
    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentWeather: CurrentWeather? = null,
    val hourly: List<HourlyForecast> = emptyList(),
    val daily: List<DailyForecast> = emptyList(),
    val weekSummary: String = "",
    val coordinates: Coordinates? = null,
    val isCurrentLocation: Boolean = true,
    val showPermissionsWarning: Boolean = false,
    val showLocationDisabledWarning: Boolean = false,
    val showNoLocationWarning: Boolean = false
)
