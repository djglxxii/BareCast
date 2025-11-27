package com.barecast.app.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barecast.app.data.local.SettingsDataStore
import com.barecast.app.domain.model.AppSettings
import com.barecast.app.domain.model.DailyForecast
import com.barecast.app.domain.model.HourlyForecast
import com.barecast.app.domain.usecase.GetHomeWeatherUseCase
import com.barecast.app.domain.usecase.HomeWeatherResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class DayDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHomeWeatherUseCase: GetHomeWeatherUseCase,
    settingsDataStore: SettingsDataStore
) : ViewModel() {
    
    private val dayTimestamp: Long = savedStateHandle["dayTimestamp"] ?: 0L
    
    private val _uiState = MutableStateFlow(DayDetailsUiState())
    val uiState: StateFlow<DayDetailsUiState> = _uiState.asStateFlow()
    
    val settings: StateFlow<AppSettings> = settingsDataStore.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )
    
    init {
        loadDayDetails()
    }
    
    private fun loadDayDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            when (val result = getHomeWeatherUseCase.execute()) {
                is HomeWeatherResult.Success -> {
                    val weather = result.weather
                    
                    // Find the daily forecast for the selected day
                    val dailyForecast = weather.daily.find { daily ->
                        isSameDay(daily.date, dayTimestamp)
                    }
                    
                    // Filter hourly forecasts for the selected day
                    val hourlyForDay = weather.hourly.filter { hourly ->
                        isSameDay(hourly.time, dayTimestamp)
                    }
                    
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            dayForecast = dailyForecast,
                            hourlyForDay = hourlyForDay,
                            errorMessage = if (dailyForecast == null) "Day details not found" else null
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
                else -> {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = "Unable to load day details"
                        )
                    }
                }
            }
        }
    }
    
    private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 * 1000 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 * 1000 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}

data class DayDetailsUiState(
    val isLoading: Boolean = false,
    val dayForecast: DailyForecast? = null,
    val hourlyForDay: List<HourlyForecast> = emptyList(),
    val errorMessage: String? = null
)
