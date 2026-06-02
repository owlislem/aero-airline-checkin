package com.example.aero.auth.entity

data class GoogleSignInRequest(
    val idToken: String,
    val fcmToken: String? = null
)
