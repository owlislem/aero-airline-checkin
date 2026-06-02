package com.example.aero.flight.workmanager

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.aero.core.retrofit.TokenManager
import com.example.aero.flight.R
import com.example.aero.flight.entity.BookingLookupRequest
import com.example.aero.flight.retrofit.FlightApi
import com.example.aero.flight.room.TripDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class FlightSyncWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkerEntryPoint {
        fun flightApi(): FlightApi
        fun tripDao(): TripDao
        fun tokenManager(): TokenManager
    }

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                WorkerEntryPoint::class.java
            )
            val userId = entryPoint.tokenManager().getUserId() ?: return Result.success()
            val dao = entryPoint.tripDao()
            val api = entryPoint.flightApi()

            dao.getTrips()
                .filter { trip -> !trip.pendingSync }
                .forEach { trip ->
                    val remote = api.lookupBooking(
                        BookingLookupRequest(trip.bookingReference, trip.passengerLastName)
                    ).copy(userId = userId, pendingSync = false)
                    dao.upsert(remote)
                }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, applicationContext.getString(R.string.error_flight_refresh_failed), e)
            Result.retry()
        }
    }

    private companion object {
        const val TAG = "FlightSyncWorker"
    }
}
