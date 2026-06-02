package com.example.aero.core.retrofit

import retrofit2.http.Body
import retrofit2.http.POST

interface TokenApi {
    @POST("refresh")
    suspend fun refresh(@Body body: Map<String, String>): RefreshResponse
}
