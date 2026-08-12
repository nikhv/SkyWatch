package com.skywatch.util

import com.skywatch.model.BoundingBox
import kotlin.math.cos

object GeoUtils {

    /**
     * Calculates a bounding box around a center latitude/longitude point
     * for a given radius in kilometers.
     */
    fun getBoundingBox(latitude: Double, longitude: Double, radiusKm: Double): BoundingBox {
        // 1 degree of latitude is approximately 111.0 km
        val deltaLat = radiusKm / 111.0
        
        // 1 degree of longitude is approximately 111.0 km * cos(latitude)
        val latRad = Math.toRadians(latitude)
        val deltaLon = radiusKm / (111.0 * cos(latRad))

        return BoundingBox(
            lamin = latitude - deltaLat,
            lomin = longitude - deltaLon,
            lamax = latitude + deltaLat,
            lomax = longitude + deltaLon
        )
    }
}
