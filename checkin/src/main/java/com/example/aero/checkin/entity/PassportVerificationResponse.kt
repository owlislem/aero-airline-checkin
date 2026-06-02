package com.example.aero.checkin.entity

data class PassportVerificationResponse(
    val verified: Boolean,
    val message: String,
    // Names of the booking fields that did not match (only present when verified == false).
    // Contains field names only, never the stored booking values, so no PII is exposed.
    val mismatchedFields: List<String>? = null
)
