package com.barecast.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.barecast.app.data.local.entity.WeatherCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    
    @Query("SELECT * FROM weather_cache WHERE locationKey = :locationKey")
    suspend fun getWeatherCache(locationKey: String): WeatherCacheEntity?
    
    @Query("SELECT * FROM weather_cache WHERE locationKey = :locationKey")
    fun observeWeatherCache(locationKey: String): Flow<WeatherCacheEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeatherCache(cache: WeatherCacheEntity)
    
    @Query("DELETE FROM weather_cache WHERE locationKey = :locationKey")
    suspend fun deleteWeatherCache(locationKey: String)
    
    @Query("DELETE FROM weather_cache WHERE timestamp < :threshold")
    suspend fun deleteOldCache(threshold: Long)
    
    @Query("DELETE FROM weather_cache")
    suspend fun clearAllCache()
}
