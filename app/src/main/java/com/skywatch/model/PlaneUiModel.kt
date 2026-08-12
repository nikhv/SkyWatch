package com.skywatch.model

data class PlaneUiModel(
    val id: String,
    val callsign: String,
    val xOffset: Float,        // Position ratio relative to center (-1.0 to 1.0)
    val yOffset: Float,        // Position ratio relative to center (-1.0 to 1.0)
    val headingDeg: Float,     // Heading in degrees (0 to 360)
    val altitudeKm: Float      // Altitude in km
)
