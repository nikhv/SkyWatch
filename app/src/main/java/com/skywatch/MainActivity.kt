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
import androidx.activity.viewModels
import com.skywatch.model.UiState
import com.skywatch.viewmodel.FlightViewModel

import android.os.Build
import com.skywatch.notification.NotificationHelper

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var locationProvider: LocationProvider
    private val viewModel: FlightViewModel by viewModels()

    // Register permission request launcher
    private val permissionRequestLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.startPeriodicRefresh()
        } else {
            binding.tvStatus.text = "Permission Denied. Cannot track location."
            Toast.makeText(this, "Location permissions needed to scan flights.", Toast.LENGTH_SHORT).show()
        }
    }

    private var testNotificationFired = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationProvider = LocationProvider(this)

        // Observe plane coordinates list
        viewModel.planes.observe(this) { planes ->
            binding.radarView.setPlanes(planes)
            
            // Step 9 Test: Trigger notification on first scan
            if (!testNotificationFired) {
                testNotificationFired = true
                val displayPlanes = if (planes.isNotEmpty()) {
                    planes
                } else {
                    listOf(PlaneUiModel("mock_test", "TEST99", 0.1f, -0.1f, 90f, 12.0f))
                }
                NotificationHelper.notifyNewPlanes(this, displayPlanes)
            }
        }

        // Observe UI loading/success/error state
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.tvStatus.text = "Scanning skies..."
                }
                is UiState.Success -> {
                    binding.tvStatus.text = "${state.count} flights overhead"
                }
                is UiState.Error -> {
                    binding.tvStatus.text = "Error: ${state.message}"
                }
            }
        }

        checkAndRequestPermissions()
    }

    private fun checkAndRequestPermissions() {
        val hasFineLocation = androidx.core.content.ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = androidx.core.content.ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        val hasNotification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            androidx.core.content.ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val locationGranted = hasFineLocation || hasCoarseLocation

        if (locationGranted && hasNotification) {
            // All necessary permissions are already granted
            viewModel.startPeriodicRefresh()
        } else {
            // Request whatever is missing
            val requestList = mutableListOf<String>()
            if (!locationGranted) {
                requestList.add(Manifest.permission.ACCESS_FINE_LOCATION)
                requestList.add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            if (!hasNotification && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestList.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            binding.tvStatus.text = "Requesting permissions..."
            permissionRequestLauncher.launch(requestList.toTypedArray())
        }
    }

    override fun onResume() {
        super.onResume()
        if (locationProvider.hasLocationPermission()) {
            viewModel.startPeriodicRefresh()
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopPeriodicRefresh() // Conserve battery when app is off-screen
    }
}
