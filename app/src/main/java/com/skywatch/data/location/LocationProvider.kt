package com.skywatch.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class LocationProvider(private val context: Context) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    /**
     * Checks if the application has been granted location permissions.
     */
    fun hasLocationPermission(): Boolean {
        val fineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineLocation || coarseLocation
    }

    /**
     * Attempts to retrieve the last known location or request current location if last known is null.
     */
    fun getLastLocation(onLocationResult: (latitude: Double, longitude: Double) -> Unit, onFailure: (Exception) -> Unit) {
        if (!hasLocationPermission()) {
            onFailure(SecurityException("Location permissions are not granted."))
            return
        }

        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    onLocationResult(location.latitude, location.longitude)
                } else {
                    // Fallback: Request a fresh one-time current location
                    getCurrentLocation(onLocationResult, onFailure)
                }
            }.addOnFailureListener {
                onFailure(it)
            }
        } catch (e: SecurityException) {
            onFailure(e)
        }
    }

    /**
     * Requests a fresh location fix.
     */
    private fun getCurrentLocation(onLocationResult: (latitude: Double, longitude: Double) -> Unit, onFailure: (Exception) -> Unit) {
        if (!hasLocationPermission()) {
            onFailure(SecurityException("Location permissions are not granted."))
            return
        }

        try {
            val cancellationToken = CancellationTokenSource().token
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken
            ).addOnSuccessListener { location: Location? ->
                if (location != null) {
                    onLocationResult(location.latitude, location.longitude)
                } else {
                    onFailure(Exception("Unable to retrieve location fix; location returned is null."))
                }
            }.addOnFailureListener {
                onFailure(it)
            }
        } catch (e: SecurityException) {
            onFailure(e)
        }
    }
}
