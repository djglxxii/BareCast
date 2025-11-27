package com.barecast.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barecast.app.data.local.SettingsDataStore
import com.barecast.app.domain.model.AppSettings
import com.barecast.app.domain.model.TemperatureUnit
import com.barecast.app.domain.model.ThemeMode
import com.barecast.app.domain.model.TimeFormat
import com.barecast.app.domain.model.WindUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {
    
    val settings: StateFlow<AppSettings> = settingsDataStore.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )
    
    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            settingsDataStore.setTemperatureUnit(unit)
        }
    }
    
    fun setWindUnit(unit: WindUnit) {
        viewModelScope.launch {
            settingsDataStore.setWindUnit(unit)
        }
    }
    
    fun setTimeFormat(format: TimeFormat) {
        viewModelScope.launch {
            settingsDataStore.setTimeFormat(format)
        }
    }
    
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsDataStore.setThemeMode(mode)
        }
    }
}
