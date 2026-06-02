package com.example.aero.flight.repository

import com.example.aero.core.entity.Trip
import com.example.aero.core.repository.FlightProvider
import com.example.aero.core.retrofit.TokenManager
import com.example.aero.flight.entity.BookingLookupRequest
import com.example.aero.flight.retrofit.FlightApi
import com.example.aero.flight.room.TripDao
import com.example.aero.flight.workmanager.FlightSyncRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class FlightRepository @Inject constructor(
    private val api: FlightApi,
    private val tripDao: TripDao,
    private val tokenManager: TokenManager,
    private val syncRepository: FlightSyncRepository
) : FlightProvider {

    override fun observeTrip(bookingReference: String): Flow<Trip?> =
        tripDao.observeTrip(bookingReference)

    override suspend fun getTrip(bookingReference: String): Trip? =
        tripDao.getTrip(bookingReference)

    override suspend fun cacheTrip(trip: Trip) {
        tripDao.upsert(trip)
    }

    suspend fun lookupBooking(bookingReference: String, lastName: String): Trip {
        val normalizedReference = bookingReference.trim().uppercase()
        val normalizedLastName = lastName.trim()

        return try {
            val remote = api.lookupBooking(BookingLookupRequest(normalizedReference, normalizedLastName))
            tripDao.upsert(remote)
            syncRepository.scheduleRefresh()
            remote
        } catch (e: Exception) {
            val cached = tripDao.getTrip(normalizedReference)
            if (cached != null && cached.passengerLastName.equals(normalizedLastName, ignoreCase = true)) {
                syncRepository.scheduleRefresh()
                cached
            } else {
                throw e
            }
        }
    }

    fun scheduleRefresh() {
        syncRepository.scheduleRefresh()
    }

    fun observeTrips(): Flow<List<Trip>> = tripDao.observeTrips()
}
