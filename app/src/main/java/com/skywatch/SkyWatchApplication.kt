package com.skywatch

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.skywatch.notification.NotificationHelper
import com.skywatch.worker.FlightMonitorWorker
import java.util.concurrent.TimeUnit

class SkyWatchApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // 1. Set up notification channel on startup
        NotificationHelper.createNotificationChannel(this)

        // 2. Schedule periodic background scanning
        scheduleFlightMonitoring()
    }

    private fun scheduleFlightMonitoring() {
        // Run only if connected to network
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        // Periodic worker runs every 15 minutes (minimum allowed by Android)
        val flightWorkRequest = PeriodicWorkRequestBuilder<FlightMonitorWorker>(
            PeriodicWorkRequest.MIN_PERIODIC_INTERVAL_MILLIS, TimeUnit.MILLISECONDS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP, // Do not restart if already scheduled
            flightWorkRequest
        )
    }

    companion object {
        private const val WORK_NAME = "skywatch_flight_monitor"
    }
}
