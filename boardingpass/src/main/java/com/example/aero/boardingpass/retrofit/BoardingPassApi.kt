package com.example.aero.boardingpass.retrofit

import com.example.aero.core.entity.Trip
import retrofit2.http.GET
import retrofit2.http.Path

interface BoardingPassApi {
    @GET("boarding-passes/{bookingReference}")
    suspend fun getBoardingPass(@Path("bookingReference") bookingReference: String): Trip
}
