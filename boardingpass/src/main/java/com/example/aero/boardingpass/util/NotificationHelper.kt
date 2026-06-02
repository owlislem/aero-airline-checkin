package com.example.aero.boardingpass.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.aero.boardingpass.R
import java.io.File
import android.util.Log
import android.Manifest

private const val TAG = "NotificationHelper"
private const val CHANNEL_ID = "downloads"
private const val NOTIFICATION_ID = 1001

class NotificationHelper(private val context: Context) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Downloads",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for PDF downloads"
            }
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel created: $CHANNEL_ID")
        }
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        } else {
            true // Permission not required on Android 12 and below
        }
    }

    fun showProgressNotification() {
        if (!hasNotificationPermission()) {
            Log.w(TAG, "POST_NOTIFICATIONS permission denied, skipping progress notification")
            return
        }

        Log.d(TAG, "Showing progress notification")
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(R.string.notification_downloading_boarding_pass))
            .setContentText(context.getString(R.string.notification_generating_pdf))
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setProgress(0, 0, true) // Indeterminate progress
            .setOngoing(true)
            .build()

        try {
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to show progress notification", e)
        }
    }

    fun showSuccessNotification(pdfFile: File) {
        if (!hasNotificationPermission()) {
            Log.w(TAG, "POST_NOTIFICATIONS permission denied, skipping success notification")
            return
        }

        Log.d(TAG, "Showing success notification for file: ${pdfFile.absolutePath}")
        
        val openIntent = Intent(Intent.ACTION_VIEW).apply {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(R.string.notification_boarding_pass_downloaded))
            .setContentText(context.getString(R.string.notification_saved_to_downloads))
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            notificationManager.notify(NOTIFICATION_ID, notification)
            Log.d(TAG, "Success notification shown")
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to show success notification", e)
        }
    }

    fun showFailureNotification(errorMessage: String) {
        if (!hasNotificationPermission()) {
            Log.w(TAG, "POST_NOTIFICATIONS permission denied, skipping failure notification")
            return
        }

        Log.d(TAG, "Showing failure notification: $errorMessage")
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(R.string.notification_download_failed))
            .setContentText(errorMessage)
            .setSmallIcon(android.R.drawable.ic_menu_save)
            .setAutoCancel(true)
            .build()

        try {
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            Log.e(TAG, "Failed to show failure notification", e)
        }
    }

    fun cancelNotification() {
        Log.d(TAG, "Canceling notification")
        notificationManager.cancel(NOTIFICATION_ID)
    }
}
