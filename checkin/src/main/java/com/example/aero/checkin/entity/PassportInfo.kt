package com.example.aero.checkin.entity

data class PassportInfo(
    val firstName: String,
    val lastName: String,
    val passportNumber: String,
    val nationality: String,
    val dateOfBirth: String,
    val expiryDate: String
)
