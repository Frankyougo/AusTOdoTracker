package com.austodotracker.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Insert
    suspend fun insert(trip: Trip): Long

    @Update
    suspend fun update(trip: Trip)

    @Delete
    suspend fun delete(trip: Trip)

    @Query("SELECT * FROM trips ORDER BY date DESC")
    fun getAllTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE id = :id")
    suspend fun getTripById(id: Long): Trip?

    @Query("SELECT * FROM trips WHERE isComplete = 0 LIMIT 1")
    suspend fun getActiveTrip(): Trip?

    @Query("SELECT * FROM trips WHERE isComplete = 1 ORDER BY date DESC")
    fun getCompletedTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE date BETWEEN :start AND :end AND isComplete = 1 ORDER BY date ASC")
    suspend fun getTripsBetween(start: Long, end: Long): List<Trip>

    @Query("DELETE FROM trips WHERE id = :id")
    suspend fun deleteById(id: Long)
}
