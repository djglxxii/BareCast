package com.barecast.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.barecast.app.domain.model.AppSettings
import com.barecast.app.domain.model.TemperatureUnit
import com.barecast.app.domain.model.ThemeMode
import com.barecast.app.domain.model.TimeFormat
import com.barecast.app.domain.model.WindUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "barecast_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private object PreferencesKeys {
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val TIME_FORMAT = stringPreferencesKey("time_format")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTED_LOCATION_ID = longPreferencesKey("selected_location_id")
        val USE_CURRENT_LOCATION = booleanPreferencesKey("use_current_location")
        val LAST_REFRESH_TIMESTAMP = longPreferencesKey("last_refresh_timestamp")
    }
    
    val settings: Flow<AppSettings> = context.dataStore.data.map { preferences ->
        AppSettings(
            temperatureUnit = preferences[PreferencesKeys.TEMPERATURE_UNIT]?.let { 
                TemperatureUnit.valueOf(it) 
            } ?: TemperatureUnit.CELSIUS,
            windUnit = preferences[PreferencesKeys.WIND_UNIT]?.let { 
                WindUnit.valueOf(it) 
            } ?: WindUnit.KMH,
            timeFormat = preferences[PreferencesKeys.TIME_FORMAT]?.let { 
                TimeFormat.valueOf(it) 
            } ?: TimeFormat.HOUR_24,
            themeMode = preferences[PreferencesKeys.THEME_MODE]?.let { 
                ThemeMode.valueOf(it) 
            } ?: ThemeMode.SYSTEM,
            selectedLocationId = preferences[PreferencesKeys.SELECTED_LOCATION_ID],
            useCurrentLocation = preferences[PreferencesKeys.USE_CURRENT_LOCATION] ?: true
        )
    }
    
    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEMPERATURE_UNIT] = unit.name
        }
    }
    
    suspend fun setWindUnit(unit: WindUnit) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WIND_UNIT] = unit.name
        }
    }
    
    suspend fun setTimeFormat(format: TimeFormat) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TIME_FORMAT] = format.name
        }
    }
    
    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }
    
    suspend fun setSelectedLocation(locationId: Long?) {
        context.dataStore.edit { preferences ->
            if (locationId != null) {
                preferences[PreferencesKeys.SELECTED_LOCATION_ID] = locationId
            } else {
                preferences.remove(PreferencesKeys.SELECTED_LOCATION_ID)
            }
        }
    }
    
    suspend fun setUseCurrentLocation(useCurrentLocation: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USE_CURRENT_LOCATION] = useCurrentLocation
        }
    }
    
    val lastRefreshTimestamp: Flow<Long> = context.dataStore.data.map { preferences ->
        preferences[PreferencesKeys.LAST_REFRESH_TIMESTAMP] ?: 0L
    }
    
    suspend fun setLastRefreshTimestamp(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_REFRESH_TIMESTAMP] = timestamp
        }
    }
}
