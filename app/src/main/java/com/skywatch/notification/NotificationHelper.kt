package com.skywatch.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.skywatch.MainActivity
import com.skywatch.R
import com.skywatch.model.PlaneUiModel

object NotificationHelper {

    private const val CHANNEL_ID = "flight_alerts"
    private const val CHANNEL_NAME = "Flight Alerts"
    private const val NOTIFICATION_ID = 1001

    /**
     * Creates the notification channel required for Android O+ (API 26+).
     * Safe to call multiple times as channel updates are handled by OS.
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts you when new flights fly overhead"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Builds and fires a notification notifying the user of new flights.
     */
    fun notifyNewPlanes(context: Context, newPlanes: List<PlaneUiModel>) {
        if (newPlanes.isEmpty()) return

        // Verify runtime permissions (required for API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return // Fail silently if user revoked notification permission
            }
        }

        // Tap action intent
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification content text
        val title = "✈️ Flight Overhead"
        val message = if (newPlanes.size == 1) {
            val plane = newPlanes[0]
            "Flight ${plane.callsign} is flying overhead at ${String.format("%.1f", plane.altitudeKm)}km."
        } else {
            "${newPlanes.size} new flights are flying overhead in your area."
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_plane)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID, builder.build())
        }
    }
}
