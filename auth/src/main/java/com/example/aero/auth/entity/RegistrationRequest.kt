package com.example.aero.auth.entity

data class RegistrationRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val fcmToken: String? = null
)
