package com.example.aero.core.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.aero.core.CHECK_IN_COMPLETED

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey val bookingReference: String,
    val userId: String?,
    val passengerFirstName: String,
    val passengerLastName: String,
    val passportNumber: String? = null,
    val nationality: String? = null,
    val passportDateOfBirth: String? = null,
    val passportExpiryDate: String? = null,
    val flightNumber: String,
    val date: String,
    val departureAirport: String,
    val departureCity: String,
    val departureTime: String,
    val arrivalAirport: String,
    val arrivalCity: String,
    val arrivalTime: String,
    val duration: String,
    val checkInStatus: String,
    val seat: String? = null,
    val gate: String? = null,
    val boardingTime: String? = null,
    val travelClass: String,
    val checkInOpen: Boolean,
    val qrPayload: String? = null,
    val carryOnBags: Int = 1,
    val checkedBags: Int = 0,
    val mealPreference: String = "No special meal",
    val wheelchairAssistance: Boolean = false,
    val hearingVisualAssistance: Boolean = false,
    val infantOnLap: Boolean = false,
    val petInCabin: Boolean = false,
    val lastUpdated: Long,
    val pendingSync: Boolean = false
) {
    val passengerName: String
        get() = "$passengerFirstName $passengerLastName"

    val isCheckedIn: Boolean
        get() = checkInStatus == CHECK_IN_COMPLETED
}
