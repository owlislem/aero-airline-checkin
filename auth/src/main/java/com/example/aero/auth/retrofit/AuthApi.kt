package com.example.aero.auth.retrofit

import com.example.aero.auth.entity.AuthResponse
import com.example.aero.auth.entity.GoogleSignInRequest
import com.example.aero.auth.entity.LoginRequest
import com.example.aero.auth.entity.RegistrationRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegistrationRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/google")
    suspend fun googleSignIn(@Body body: GoogleSignInRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: Map<String, String>)
}
