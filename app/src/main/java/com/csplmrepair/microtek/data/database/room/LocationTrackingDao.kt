package com.csplmrepair.microtek.data.database.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LocationTrackingDao {

    @Insert
    fun insertLocationDetails(locationDetailsEntity:LocationDetailsEntity)

    @Query("SELECT * FROM location_tracking WHERE sync = 0")
     fun getPendingLocationDetails(): List<LocationDetailsEntity>

}