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

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var locationProvider: LocationProvider
    private val viewModel: FlightViewModel by viewModels()

    // Register permission request launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.startPeriodicRefresh()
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

        // Observe plane coordinates list
        viewModel.planes.observe(this) { planes ->
            binding.radarView.setPlanes(planes)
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

        // Check permissions and begin tracking
        if (locationProvider.hasLocationPermission()) {
            viewModel.startPeriodicRefresh()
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
