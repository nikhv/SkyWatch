package com.skywatch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.skywatch.data.location.LocationProvider
import com.skywatch.data.remote.RetrofitClient
import com.skywatch.data.repository.FlightRepository
import com.skywatch.model.PlaneUiModel
import com.skywatch.model.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FlightViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FlightRepository(RetrofitClient.openSkyApi)
    private val locationProvider = LocationProvider(application)

    private val _planes = MutableLiveData<List<PlaneUiModel>>()
    val planes: LiveData<List<PlaneUiModel>> = _planes

    private val _uiState = MutableLiveData<UiState>()
    val uiState: LiveData<UiState> = _uiState

    private var refreshJob: Job? = null
    private val radiusKm = 15.0 // Scans a 15km radius

    fun startPeriodicRefresh() {
        if (refreshJob != null) return // Already running

        refreshJob = viewModelScope.launch {
            while (isActive) {
                _uiState.postValue(UiState.Loading)
                
                locationProvider.getLastLocation(
                    onLocationResult = { latitude, longitude ->
                        viewModelScope.launch {
                            try {
                                val result = repository.getFlightsNearby(
                                    userLat = latitude,
                                    userLon = longitude,
                                    radiusKm = radiusKm
                                )
                                _planes.postValue(result)
                                _uiState.postValue(UiState.Success(result.size))
                            } catch (e: Exception) {
                                _uiState.postValue(UiState.Error(e.message ?: "Failed to query flights."))
                            }
                        }
                    },
                    onFailure = { error ->
                        _uiState.postValue(UiState.Error(error.message ?: "Could not get location."))
                    }
                )

                // Refresh interval (OpenSky has 10s rate limit for anonymous, 15s is safe)
                delay(15000)
            }
        }
    }

    fun stopPeriodicRefresh() {
        refreshJob?.cancel()
        refreshJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopPeriodicRefresh()
    }
}
