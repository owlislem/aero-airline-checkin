package com.example.aero.boardingpass.repository

import android.content.Context
import android.util.Log
import com.example.aero.boardingpass.util.BoardingPassPdfGenerator
import com.example.aero.boardingpass.retrofit.BoardingPassApi
import com.example.aero.boardingpass.util.NotificationHelper
import com.example.aero.core.entity.Trip
import com.example.aero.core.repository.FlightProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

private const val TAG = "BoardingPassRepository"

@Singleton
class BoardingPassRepository @Inject constructor(
    private val api: BoardingPassApi,
    private val flightProvider: FlightProvider,
    private val pdfGenerator: BoardingPassPdfGenerator,
    @ApplicationContext private val context: Context
) {
    private val notificationHelper = NotificationHelper(context)

    fun observeBoardingPass(bookingReference: String): Flow<Trip?> =
        flightProvider.observeTrip(bookingReference)

    suspend fun refreshBoardingPass(bookingReference: String) {
        try {
            val remote = api.getBoardingPass(bookingReference)
            flightProvider.cacheTrip(remote)
        } catch (_: Exception) {
            // Offline access intentionally keeps the cached boarding pass visible.
        }
    }

    fun downloadPdf(trip: Trip): File {
        Log.d(TAG, "Starting PDF download for booking: ${trip.bookingReference}")

        // NotificationHelper self-guards on POST_NOTIFICATIONS, so we always ask it to
        // show progress; it silently skips (and logs) when permission is not granted.
        notificationHelper.showProgressNotification()

        return try {
            val file = pdfGenerator.generate(trip)
            Log.d(TAG, "PDF generated successfully: ${file.absolutePath}")
            notificationHelper.showSuccessNotification(file)
            file
        } catch (e: Exception) {
            Log.e(TAG, "PDF generation failed", e)
            val errorMessage = e.localizedMessage ?: "Unknown error"
            notificationHelper.showFailureNotification(errorMessage)
            throw e
        }
    }
}
