package com.example.aero.core.repository

import com.example.aero.core.entity.Trip
import kotlinx.coroutines.flow.Flow

interface FlightProvider {
    fun observeTrip(bookingReference: String): Flow<Trip?>
    suspend fun getTrip(bookingReference: String): Trip?
    suspend fun cacheTrip(trip: Trip)
}
