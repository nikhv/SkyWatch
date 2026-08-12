package com.skywatch.data.repository

import com.skywatch.data.remote.OpenSkyApiService
import com.skywatch.model.Flight
import com.skywatch.model.PlaneUiModel
import com.skywatch.util.GeoUtils
import kotlin.math.cos

class FlightRepository(private val apiService: OpenSkyApiService) {

    /**
     * Queries OpenSky for flights in a radius around the user, filters by altitude,
     * and maps their coordinates to relative radar offsets (-1.0 to 1.0).
     */
    suspend fun getFlightsNearby(
        userLat: Double,
        userLon: Double,
        radiusKm: Double
    ): List<PlaneUiModel> {
        val box = GeoUtils.getBoundingBox(userLat, userLon, radiusKm)

        // Request states from OpenSky
        val response = apiService.getStates(
            lamin = box.lamin,
            lomin = box.lomin,
            lamax = box.lamax,
            lomax = box.lomax
        )

        val statesList = response.states ?: return emptyList()

        // Map raw array items to Flight domain objects
        val flights = statesList.mapNotNull { state ->
            val icao = state[0] as? String ?: return@mapNotNull null
            val callsign = (state[1] as? String)?.trim() ?: "N/A"
            val lon = (state[5] as? Number)?.toDouble() ?: return@mapNotNull null
            val lat = (state[6] as? Number)?.toDouble() ?: return@mapNotNull null
            val alt = (state[7] as? Number)?.toDouble() ?: return@mapNotNull null // geo_altitude

            // Filter: 2km to 20km (2000m to 20000m)
            if (alt < 2000.0 || alt > 20000.0) return@mapNotNull null

            Flight(
                icao24 = icao,
                callsign = callsign.ifBlank { "N/A" },
                longitude = lon,
                latitude = lat,
                altitudeMeters = alt,
                velocityMps = (state[9] as? Number)?.toDouble(),
                headingDeg = (state[10] as? Number)?.toDouble(),
                verticalRateMps = (state[11] as? Number)?.toDouble()
            )
        }

        // Map Flight domain models to Radar coordinates (-1.0 to 1.0)
        // deltaLat and deltaLon are the maximum ranges from the center
        val deltaLat = radiusKm / 111.0
        val latRad = Math.toRadians(userLat)
        val deltaLon = radiusKm / (111.0 * cos(latRad))

        return flights.map { flight ->
            // Calculate relative offset from user location
            val xOffset = (flight.longitude - userLon) / deltaLon
            // Negate Y coordinate: Latitude increases going North (up),
            // but Android screen coordinates Y increases going South (down)
            val yOffset = -((flight.latitude - userLat) / deltaLat)

            PlaneUiModel(
                id = flight.icao24,
                callsign = flight.callsign,
                xOffset = xOffset.toFloat(),
                yOffset = yOffset.toFloat(),
                headingDeg = flight.headingDeg?.toFloat() ?: 0f,
                altitudeKm = (flight.altitudeMeters / 1000.0).toFloat()
            )
        }
    }
}
