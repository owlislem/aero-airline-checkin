package com.example.aero.checkin.repository

import com.example.aero.checkin.entity.CheckInSelection
import com.example.aero.checkin.entity.PassportInfo
import com.example.aero.checkin.entity.PassportVerificationRequest
import com.example.aero.checkin.entity.PassportVerificationResponse
import com.example.aero.checkin.entity.Seat
import com.example.aero.checkin.retrofit.CheckInApi
import com.example.aero.core.CHECK_IN_COMPLETED
import com.example.aero.core.entity.Trip
import com.example.aero.core.repository.FlightProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckInRepository @Inject constructor(
    private val api: CheckInApi,
    private val flightProvider: FlightProvider
) {
    suspend fun getSeatMap(bookingReference: String): List<Seat> =
        api.getSeatMap(bookingReference)

    suspend fun verifyPassport(bookingReference: String, passport: PassportInfo): PassportVerificationResponse =
        api.verifyPassport(bookingReference, PassportVerificationRequest(passport))

    suspend fun completeCheckIn(
        bookingReference: String,
        passport: PassportInfo,
        selection: CheckInSelection
    ): Trip {
        val existing = flightProvider.getTrip(bookingReference)
            ?: throw IllegalStateException()

        val payload = "AERO|${existing.bookingReference}|${existing.flightNumber}|${selection.seatNumber}|${existing.passengerName}"
        val updated = existing.copy(
            passportNumber = passport.passportNumber,
            nationality = passport.nationality,
            passportDateOfBirth = passport.dateOfBirth,
            passportExpiryDate = passport.expiryDate,
            checkInStatus = CHECK_IN_COMPLETED,
            seat = selection.seatNumber,
            qrPayload = payload,
            carryOnBags = selection.carryOnBags,
            checkedBags = selection.checkedBags,
            mealPreference = selection.mealPreference,
            wheelchairAssistance = selection.wheelchairAssistance,
            hearingVisualAssistance = selection.hearingVisualAssistance,
            infantOnLap = selection.infantOnLap,
            petInCabin = selection.petInCabin,
            lastUpdated = System.currentTimeMillis(),
            pendingSync = true
        )
        flightProvider.cacheTrip(updated)
        return updated
    }
}
