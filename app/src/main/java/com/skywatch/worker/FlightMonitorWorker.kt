package com.skywatch.worker

import android.content.Context
import android.location.Location
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Tasks
import com.skywatch.data.local.PlaneCache
import com.skywatch.data.location.LocationProvider
import com.skywatch.data.remote.RetrofitClient
import com.skywatch.data.repository.FlightRepository
import com.skywatch.model.PlaneUiModel
import com.skywatch.notification.NotificationHelper
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

class FlightMonitorWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val repository = FlightRepository(RetrofitClient.openSkyApi)
    private val locationProvider = LocationProvider(applicationContext)
    private val planeCache = PlaneCache(applicationContext)

    override suspend fun doWork(): Result {
        // 1. Double check permission status
        if (!locationProvider.hasLocationPermission()) {
            return Result.failure()
        }

        // 2. Fetch location synchronously
        val location = getDeviceLocationSync() ?: return Result.retry()

        // 3. Query OpenSky API using user location (using 3km radius for Delhi)
        val userLat = location.latitude
        val userLon = location.longitude
        val radiusKm = 3.0 // Matches Delhi test radius

        return try {
            val currentPlanes = repository.getFlightsNearby(userLat, userLon, radiusKm)
            val currentIds = currentPlanes.map { it.id }.toSet()

            // 4. Find new plane IDs entering airspace
            val newIds = planeCache.findNewPlanes(currentIds)
            if (newIds.isNotEmpty()) {
                val newPlanes = currentPlanes.filter { it.id in newIds }
                
                // 5. Send notification
                NotificationHelper.notifyNewPlanes(applicationContext, newPlanes)
            }

            // 6. Update cache for next iteration
            planeCache.updateKnownPlanes(currentIds)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    /**
     * Helper to fetch the current location synchronously inside WorkManager thread pool.
     */
    private fun getDeviceLocationSync(): Location? {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(applicationContext)
        return try {
            // Request high accuracy fresh location coordinate
            val task = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            )
            // Await synchronously for maximum 10 seconds
            Tasks.await(task, 10, TimeUnit.SECONDS)
        } catch (e: ExecutionException) {
            null
        } catch (e: InterruptedException) {
            null
        } catch (e: TimeoutException) {
            null
        }
    }
}
