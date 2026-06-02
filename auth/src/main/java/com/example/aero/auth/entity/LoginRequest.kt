package com.example.aero.auth.entity

data class LoginRequest(
    val email: String,
    val password: String,
    val fcmToken: String? = null
)
