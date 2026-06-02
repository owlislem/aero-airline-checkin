package com.example.aero.navigation

sealed class AeroDestination(val route: String) {
    object Login : AeroDestination("login")
    object Register : AeroDestination("register")
    object Lookup : AeroDestination("lookup")

    object Hub : AeroDestination("hub/{bookingReference}") {
        fun createRoute(ref: String) = "hub/$ref"
    }

    object Passport : AeroDestination("passport/{bookingReference}") {
        fun createRoute(ref: String) = "passport/$ref"
    }

    object Details : AeroDestination("details/{bookingReference}") {
        fun createRoute(ref: String) = "details/$ref"
    }

    object Seat : AeroDestination("seat/{bookingReference}") {
        fun createRoute(ref: String) = "seat/$ref"
    }

    object Baggage : AeroDestination("baggage/{bookingReference}") {
        fun createRoute(ref: String) = "baggage/$ref"
    }

    object Boarding : AeroDestination("boarding/{bookingReference}") {
        fun createRoute(ref: String) = "boarding/$ref"
    }
}
