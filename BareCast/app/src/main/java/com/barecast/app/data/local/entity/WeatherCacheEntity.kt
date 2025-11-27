package com.barecast.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity for caching weather data
 */
@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey
    val locationKey: String, // Format: "lat_lon"
    val locationName: String,
    val weatherJson: String, // Serialized WeatherBundle
    val timestamp: Long
)

/**
 * Entity for saved locations
 */
@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
