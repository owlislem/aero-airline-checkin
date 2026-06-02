package com.example.aero.checkin.workmanager

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.aero.checkin.R
import com.example.aero.checkin.entity.CheckInSelection
import com.example.aero.checkin.entity.CompleteCheckInRequest
import com.example.aero.checkin.entity.PassportInfo
import com.example.aero.checkin.retrofit.CheckInApi
import com.example.aero.flight.room.TripDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class AeroSyncWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkerEntryPoint {
        fun checkInApi(): CheckInApi
        fun tripDao(): TripDao
    }

    override suspend fun doWork(): Result {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                WorkerEntryPoint::class.java
            )
            val api = entryPoint.checkInApi()
            val dao = entryPoint.tripDao()

            dao.getPendingTrips().forEach { trip ->
                val passport = PassportInfo(
                    firstName = trip.passengerFirstName,
                    lastName = trip.passengerLastName,
                    passportNumber = requireNotNull(trip.passportNumber),
                    nationality = requireNotNull(trip.nationality),
                    dateOfBirth = requireNotNull(trip.passportDateOfBirth),
                    expiryDate = requireNotNull(trip.passportExpiryDate)
                )
                val selection = CheckInSelection(
                    seatNumber = requireNotNull(trip.seat),
                    carryOnBags = trip.carryOnBags,
                    checkedBags = trip.checkedBags,
                    mealPreference = trip.mealPreference,
                    wheelchairAssistance = trip.wheelchairAssistance,
                    hearingVisualAssistance = trip.hearingVisualAssistance,
                    infantOnLap = trip.infantOnLap,
                    petInCabin = trip.petInCabin
                )
                val synced = api.completeCheckIn(
                    trip.bookingReference,
                    CompleteCheckInRequest(passport, selection)
                ).copy(userId = trip.userId, pendingSync = false)
                dao.upsert(synced)
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, applicationContext.getString(R.string.error_check_in_sync_failed), e)
            Result.retry()
        }
    }

    private companion object {
        const val TAG = "AeroSyncWorker"
    }
}
