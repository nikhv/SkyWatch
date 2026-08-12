package com.skywatch.model

data class Flight(
    val icao24: String,
    val callsign: String,
    val longitude: Double,
    val latitude: Double,
    val altitudeMeters: Double,
    val velocityMps: Double?,
    val headingDeg: Double?,
    val verticalRateMps: Double?
)
