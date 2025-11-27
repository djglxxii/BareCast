package com.barecast.app.core

/**
 * Application constants
 */
object Constants {
    // Refresh rate limiting
    const val MIN_REFRESH_INTERVAL_MINUTES = 10
    const val AUTO_REFRESH_INTERVAL_MINUTES = 30
    
    // Cache duration
    const val CACHE_DURATION_HOURS = 24
    
    // API limits
    const val HOURLY_FORECAST_COUNT = 24
    const val DAILY_FORECAST_COUNT = 10
    
    // Location
    const val LOCATION_UPDATE_INTERVAL_MS = 10000L
    const val LOCATION_FASTEST_INTERVAL_MS = 5000L
    const val LOCATION_TIMEOUT_MS = 30000L
    
    // UI
    const val ANIMATION_DURATION_MS = 300
    const val SHIMMER_DURATION_MS = 1000
}
