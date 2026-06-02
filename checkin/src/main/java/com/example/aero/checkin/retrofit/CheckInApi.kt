package com.example.aero.checkin.retrofit

import com.example.aero.checkin.entity.CompleteCheckInRequest
import com.example.aero.checkin.entity.PassportVerificationRequest
import com.example.aero.checkin.entity.PassportVerificationResponse
import com.example.aero.checkin.entity.Seat
import com.example.aero.core.entity.Trip
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface CheckInApi {
    @GET("bookings/{bookingReference}/seats")
    suspend fun getSeatMap(@Path("bookingReference") bookingReference: String): List<Seat>

    @POST("bookings/{bookingReference}/verify-passport")
    suspend fun verifyPassport(
        @Path("bookingReference") bookingReference: String,
        @Body body: PassportVerificationRequest
    ): PassportVerificationResponse

    @POST("bookings/{bookingReference}/check-in")
    suspend fun completeCheckIn(
        @Path("bookingReference") bookingReference: String,
        @Body body: CompleteCheckInRequest
    ): Trip
}
