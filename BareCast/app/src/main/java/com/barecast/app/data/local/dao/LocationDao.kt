package com.barecast.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.barecast.app.data.local.entity.SavedLocationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    
    @Query("SELECT * FROM saved_locations ORDER BY isDefault DESC, addedAt DESC")
    fun getAllLocations(): Flow<List<SavedLocationEntity>>
    
    @Query("SELECT * FROM saved_locations WHERE id = :id")
    suspend fun getLocationById(id: Long): SavedLocationEntity?
    
    @Query("SELECT * FROM saved_locations WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultLocation(): SavedLocationEntity?
    
    @Query("SELECT * FROM saved_locations WHERE isDefault = 1 LIMIT 1")
    fun observeDefaultLocation(): Flow<SavedLocationEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(location: SavedLocationEntity): Long
    
    @Update
    suspend fun updateLocation(location: SavedLocationEntity)
    
    @Delete
    suspend fun deleteLocation(location: SavedLocationEntity)
    
    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteLocationById(id: Long)
    
    @Query("UPDATE saved_locations SET isDefault = 0")
    suspend fun clearDefaultLocation()
    
    @Query("UPDATE saved_locations SET isDefault = 1 WHERE id = :id")
    suspend fun setDefaultLocation(id: Long)
    
    @Query("SELECT COUNT(*) FROM saved_locations")
    suspend fun getLocationCount(): Int
}
