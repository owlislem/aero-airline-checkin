package com.example.aero.boardingpass.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.example.aero.boardingpass.R
import com.example.aero.core.entity.Trip
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "BoardingPassPdfGenerator"

@Singleton
class BoardingPassPdfGenerator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val qrCodeGenerator: QrCodeGenerator
) {
    fun generate(trip: Trip): File {
        Log.d(TAG, "Starting PDF generation for booking: ${trip.bookingReference}")
        
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val titlePaint = Paint().apply {
            color = Color.rgb(0, 31, 63)
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint().apply {
            color = Color.rgb(80, 90, 110)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 20f
        }

        canvas.drawText(context.getString(R.string.pdf_title), 56f, 72f, titlePaint)
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.passenger), trip.passengerName, 56f, 132f)
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.flight), trip.flightNumber, 56f, 192f)
        drawPair(
            canvas,
            labelPaint,
            textPaint,
            context.getString(R.string.route),
            context.getString(R.string.route_value, trip.departureAirport, trip.arrivalAirport),
            300f,
            192f
        )
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.date), trip.date, 56f, 252f)
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.boarding), trip.boardingTime ?: context.getString(R.string.to_be_determined), 300f, 252f)
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.seat), trip.seat.orEmpty(), 56f, 312f)
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.gate), trip.gate ?: context.getString(R.string.to_be_determined), 300f, 312f)
        drawPair(canvas, labelPaint, textPaint, context.getString(R.string.booking), trip.bookingReference, 56f, 372f)
        val qrPayload = trip.qrPayload ?: trip.bookingReference
        val qrBitmap = qrCodeGenerator.generate(qrPayload, size = 420)
        canvas.drawBitmap(qrBitmap, null, Rect(56, 420, 256, 620), null)
        canvas.drawText(context.getString(R.string.qr_payload, qrPayload), 300f, 478f, textPaint)

        document.finishPage(page)

        val fileName = "boarding-pass-${trip.bookingReference}.pdf"
        Log.d(TAG, "Saving PDF to: $fileName")
        
        val file = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ - Use MediaStore to save to public Downloads
            saveToMediaStore(document, fileName)
        } else {
            // Android 9 and below - Use legacy external storage
            saveLegacy(document, fileName)
        }
        
        document.close()
        Log.d(TAG, "PDF generation completed: ${file.absolutePath}")
        return file
    }

    private fun saveToMediaStore(document: PdfDocument, fileName: String): File {
        Log.d(TAG, "Saving to MediaStore: $fileName")
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }

        val uri = context.contentResolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
            ?: throw Exception("Failed to create MediaStore entry")

        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            document.writeTo(outputStream)
        } ?: throw Exception("Failed to open output stream")

        // Return a File object pointing to the Downloads directory
        val downloadsDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
        Log.d(TAG, "File saved to MediaStore: ${downloadsDir.absolutePath}")
        return downloadsDir
    }

    private fun saveLegacy(document: PdfDocument, fileName: String): File {
        Log.d(TAG, "Saving using legacy method: $fileName")
        val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val file = File(dir, fileName)
        FileOutputStream(file).use { document.writeTo(it) }
        Log.d(TAG, "File saved legacy: ${file.absolutePath}")
        return file
    }

    private fun drawPair(
        canvas: Canvas,
        labelPaint: Paint,
        textPaint: Paint,
        label: String,
        value: String,
        x: Float,
        y: Float
    ) {
        canvas.drawText(label.uppercase(), x, y, labelPaint)
        canvas.drawText(value, x, y + 28f, textPaint)
    }
}
