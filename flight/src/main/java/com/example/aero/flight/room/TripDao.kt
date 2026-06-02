package com.example.aero.flight.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.aero.core.entity.Trip
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(trip: Trip)

    @Query("SELECT * FROM trips ORDER BY lastUpdated DESC")
    fun observeTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE bookingReference = :bookingReference LIMIT 1")
    fun observeTrip(bookingReference: String): Flow<Trip?>

    @Query("SELECT * FROM trips WHERE bookingReference = :bookingReference LIMIT 1")
    suspend fun getTrip(bookingReference: String): Trip?

    @Query("SELECT * FROM trips ORDER BY lastUpdated DESC")
    suspend fun getTrips(): List<Trip>

    @Query("SELECT * FROM trips WHERE pendingSync = 1")
    suspend fun getPendingTrips(): List<Trip>
}
