package com.example.aero.flight.retrofit

import com.example.aero.flight.entity.BookingLookupRequest
import com.example.aero.core.entity.Trip
import retrofit2.http.Body
import retrofit2.http.POST

interface FlightApi {
    @POST("bookings/lookup")
    suspend fun lookupBooking(@Body body: BookingLookupRequest): Trip
}
