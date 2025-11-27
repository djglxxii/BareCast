package com.barecast.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.barecast.app.data.local.dao.LocationDao
import com.barecast.app.data.local.dao.WeatherDao
import com.barecast.app.data.local.entity.SavedLocationEntity
import com.barecast.app.data.local.entity.WeatherCacheEntity

@Database(
    entities = [
        WeatherCacheEntity::class,
        SavedLocationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BareCastDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
    abstract fun locationDao(): LocationDao
    
    companion object {
        const val DATABASE_NAME = "barecast_db"
    }
}
