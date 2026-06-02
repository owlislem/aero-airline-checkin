package com.example.aero.checkin.entity

data class CheckInSelection(
    val seatNumber: String,
    val carryOnBags: Int,
    val checkedBags: Int,
    val mealPreference: String,
    val wheelchairAssistance: Boolean,
    val hearingVisualAssistance: Boolean,
    val infantOnLap: Boolean,
    val petInCabin: Boolean
)
