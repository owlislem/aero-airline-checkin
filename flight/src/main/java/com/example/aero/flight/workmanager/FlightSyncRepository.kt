package com.example.aero.flight.workmanager

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlightSyncRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun scheduleRefresh() {
        val request = OneTimeWorkRequestBuilder<FlightSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "aero-flight-refresh",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
