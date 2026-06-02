package com.example.aero.checkin.entity

data class CompleteCheckInRequest(
    val passport: PassportInfo,
    val selection: CheckInSelection
)
