package com.csplmrepair.microtek.data.database

import androidx.room.Database
import androidx.room.InvalidationTracker
import androidx.room.RoomDatabase
import com.csplmrepair.microtek.data.database.room.LocationDetailsEntity
import com.csplmrepair.microtek.data.database.room.LocationTrackingDao

@Database(entities = [LocationDetailsEntity::class], version = 1, exportSchema = false)
abstract class MyAppDB : RoomDatabase() {

    // This is how it should look:
    abstract fun locationTrackingDao(): LocationTrackingDao
}