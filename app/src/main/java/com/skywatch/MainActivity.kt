package com.skywatch

import android.os.Bundle
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.skywatch.databinding.ActivityMainBinding
import com.skywatch.model.PlaneUiModel

import android.Manifest
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.skywatch.data.location.LocationProvider

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var locationProvider: LocationProvider

    // Register permission request launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            fetchDeviceLocation()
        } else {
            binding.tvStatus.text = "Permission Denied. Cannot track location."
            Toast.makeText(this, "Permissions needed to scan flights.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationProvider = LocationProvider(this)

        // Mock fake planes to test RadarView rendering (Step 3)
        val fakePlanes = listOf(
            PlaneUiModel(
                id = "1",
                callsign = "AI302",
                xOffset = 0.2f,     // Top right quadrant
                yOffset = -0.3f,
                headingDeg = 45f,   // Heading North-East
                altitudeKm = 3.5f   // Low altitude -> Yellow
            ),
            PlaneUiModel(
                id = "2",
                callsign = "LH450",
                xOffset = -0.5f,    // Bottom left quadrant
                yOffset = 0.4f,
                headingDeg = 220f,  // Heading South-West
                altitudeKm = 8.2f   // Medium altitude -> Cyan
            ),
            PlaneUiModel(
                id = "3",
                callsign = "UA901",
                xOffset = 0.7f,     // Far right outer circle
                yOffset = 0.6f,
                headingDeg = 270f,  // Heading West
                altitudeKm = 11.5f  // High altitude -> White-gray
            )
        )

        binding.radarView.setPlanes(fakePlanes)

        // Check and fetch location
        if (locationProvider.hasLocationPermission()) {
            fetchDeviceLocation()
        } else {
            binding.tvStatus.text = "Requesting location permission..."
            locationPermissionRequest.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun fetchDeviceLocation() {
        binding.tvStatus.text = "Fetching location..."
        locationProvider.getLastLocation(
            onLocationResult = { latitude, longitude ->
                binding.tvStatus.text = String.format(
                    "Location: %.4f, %.4f | 3 planes (Mock)",
                    latitude,
                    longitude
                )
            },
            onFailure = { error ->
                binding.tvStatus.text = "Error getting location: ${error.message}"
            }
        )
    }
}
