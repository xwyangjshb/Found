package com.found.app.data.dao

import androidx.room.*
import com.found.app.data.entity.Location
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {
    
    @Query("SELECT * FROM locations ORDER BY name ASC")
    fun getAllLocations(): Flow<List<Location>>
    
    @Query("SELECT * FROM locations WHERE id = :id")
    suspend fun getLocationById(id: Int): Location?
    
    @Query("SELECT * FROM locations WHERE name LIKE '%' || :query || '%'")
    fun searchLocations(query: String): Flow<List<Location>>
    
    @Insert
    suspend fun insertLocation(location: Location): Long
    
    @Update
    suspend fun updateLocation(location: Location)
    
    @Delete
    suspend fun deleteLocation(location: Location)
    
    @Query("DELETE FROM locations WHERE id = :id")
    suspend fun deleteLocationById(id: Int)
    
    @Query("SELECT COUNT(*) FROM items WHERE locationId = :locationId")
    suspend fun getItemCountByLocation(locationId: Int): Int
}