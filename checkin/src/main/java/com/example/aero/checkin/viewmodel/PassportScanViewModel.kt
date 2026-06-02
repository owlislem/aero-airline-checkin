package com.example.aero.checkin.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aero.checkin.R
import com.example.aero.checkin.util.PassportOcrParser
import com.example.aero.checkin.entity.PassportInfo
import com.example.aero.checkin.entity.PassportVerificationResponse
import com.example.aero.checkin.repository.CheckInRepository
import com.example.aero.checkin.repository.CheckInSessionStore
import com.example.aero.core.state.UiState
import com.example.aero.core.entity.Trip
import com.example.aero.core.repository.FlightProvider
import com.example.aero.core.ERROR_MESSAGE
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

enum class PassportScanState {
    IDLE,
    CAMERA_OPEN,
    CAPTURED_PHOTO,
    SCAN_PROCESSING,
    SCAN_SUCCESS,
    SCAN_ERROR,
    CONFIRMED
}

@HiltViewModel
class PassportScanViewModel @Inject constructor(
    private val repository: CheckInRepository,
    private val flightProvider: FlightProvider,
    private val sessionStore: CheckInSessionStore,
    private val ocrParser: PassportOcrParser,
    @ApplicationContext private val appContext: Context
) : ViewModel() {
    val passportInfo = sessionStore.passportInfo
    val verificationState = sessionStore.verificationState

    private val _tripState = MutableStateFlow<UiState<Trip>?>(null)
    val tripState: StateFlow<UiState<Trip>?> = _tripState.asStateFlow()

    private val _scanState = MutableStateFlow(PassportScanState.IDLE)
    val scanState: StateFlow<PassportScanState> = _scanState.asStateFlow()

    fun loadTrip(bookingReference: String) {
        viewModelScope.launch {
            _tripState.value = UiState.Loading
            flightProvider.observeTrip(bookingReference).collect { trip ->
                if (trip != null) {
                    _tripState.value = UiState.Success(trip)
                    _scanState.value = PassportScanState.CAMERA_OPEN
                }
            }
        }
    }

    fun onCameraReady() {
        _scanState.value = PassportScanState.CAMERA_OPEN
    }

    fun onPhotoCaptured() {
        _scanState.value = PassportScanState.CAPTURED_PHOTO
    }

    fun scanPassport(context: Context, imageUri: Uri, bookingReference: String) {
        viewModelScope.launch {
            _scanState.value = PassportScanState.SCAN_PROCESSING
            logScanStateTransition("SCAN_PROCESSING")
            sessionStore.setVerificationState(UiState.Loading)
            try {
                val image = InputImage.fromFilePath(context, imageUri)
                val recognizedText = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    .process(image)
                    .await()
                    .text
                
                // Log OCR extraction
                logOcrExtraction(recognizedText)
                
                val parsed = ocrParser.parse(recognizedText)
                
                // Log parsed passport object
                logParsedPassport(parsed)
                
                sessionStore.setPassportInfo(parsed)
                
                // Log verification request
                logVerificationRequest(bookingReference, parsed)
                
                val response = repository.verifyPassport(bookingReference, parsed)
                
                // Log verification response
                logVerificationResponse(response)
                
                sessionStore.setVerificationState(UiState.Success(response))
                _scanState.value = PassportScanState.SCAN_SUCCESS
                logScanStateTransition("SCAN_SUCCESS")
            } catch (e: HttpException) {
                // The server reached a decision but returned a non-2xx status. A passport
                // mismatch is NOT an HTTP error - it comes back as 200 with verified=false -
                // so any HttpException here is a genuine server/authorization/validation
                // failure. Switch on the real status code and surface the server's own
                // reason (from the error body) instead of matching on the message string.
                logScanError(e)

                val serverMessage = readErrorMessage(e)
                val errorMessage = when (e.code()) {
                    400, 422 -> serverMessage ?: appContext.getString(R.string.error_invalid_passport_data)
                    401 -> appContext.getString(R.string.error_authentication_failed)
                    403 -> serverMessage ?: appContext.getString(R.string.error_booking_access_denied)
                    404 -> appContext.getString(R.string.error_booking_not_found)
                    in 500..599 -> appContext.getString(R.string.error_server)
                    else -> serverMessage ?: ERROR_MESSAGE
                }

                sessionStore.setVerificationState(UiState.Error(errorMessage))
                _scanState.value = PassportScanState.SCAN_ERROR
                logScanStateTransition("SCAN_ERROR")
            } catch (e: IOException) {
                // No response reached the server (offline, timeout, DNS, etc.). This is a
                // connectivity problem, not a passport problem - keep the messages distinct
                // so an offline user is never told their passport details are wrong.
                logScanError(e)

                sessionStore.setVerificationState(
                    UiState.Error(appContext.getString(R.string.error_no_internet))
                )
                _scanState.value = PassportScanState.SCAN_ERROR
                logScanStateTransition("SCAN_ERROR")
            } catch (e: Exception) {
                // Anything else (e.g. image decode/OCR failure) - generic fallback.
                logScanError(e)

                sessionStore.setVerificationState(
                    UiState.Error(e.localizedMessage ?: ERROR_MESSAGE)
                )
                _scanState.value = PassportScanState.SCAN_ERROR
                logScanStateTransition("SCAN_ERROR")
            }
        }
    }

    fun confirmScan() {
        _scanState.value = PassportScanState.CONFIRMED
        logScanStateTransition("CONFIRMED")
    }

    fun resetScanState() {
        logRetryReset()
        sessionStore.setPassportInfo(null)
        sessionStore.setVerificationState(null)
        _scanState.value = PassportScanState.CAMERA_OPEN
        logScanStateTransition("CAMERA_OPEN (after retry)")
    }

    // ============ Debug Logging Functions ============
    
    private fun logScanStateTransition(state: String) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, "PASSPORT_SCAN: State transition → $state")
        }
    }

    private fun logOcrExtraction(rawText: String) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, "PASSPORT_OCR: Raw OCR text extracted (${rawText.length} chars)")
            Log.d(TAG, "PASSPORT_OCR: Raw text:\n$rawText")
        }
    }

    private fun logParsedPassport(parsed: PassportInfo?) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            if (parsed != null) {
                Log.d(TAG, "PASSPORT_OCR: Parsed passport data:")
                Log.d(TAG, "  - Passport Number: ${maskPassportNumber(parsed.passportNumber)}")
                Log.d(TAG, "  - First Name: ${parsed.firstName}")
                Log.d(TAG, "  - Last Name: ${parsed.lastName}")
                Log.d(TAG, "  - Nationality: ${parsed.nationality}")
                Log.d(TAG, "  - Date of Birth: ${parsed.dateOfBirth}")
                Log.d(TAG, "  - Expiry Date: ${parsed.expiryDate}")
            } else {
                Log.w(TAG, "PASSPORT_OCR: Parsed passport is null")
            }
        }
    }

    private fun logVerificationRequest(bookingReference: String, parsed: PassportInfo?) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, "PASSPORT_VERIFY: Sending verification request")
            Log.d(TAG, "  - Booking Reference: $bookingReference")
            if (parsed != null) {
                Log.d(TAG, "  - Passport Number: ${maskPassportNumber(parsed.passportNumber)}")
                Log.d(TAG, "  - First Name: ${parsed.firstName}")
                Log.d(TAG, "  - Last Name: ${parsed.lastName}")
                Log.d(TAG, "  - Nationality: ${parsed.nationality}")
                Log.d(TAG, "  - Date of Birth: ${parsed.dateOfBirth}")
                Log.d(TAG, "  - Expiry Date: ${parsed.expiryDate}")
            }
        }
    }

    private fun logVerificationResponse(response: PassportVerificationResponse) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, "PASSPORT_VERIFY: Verification response received")
            Log.d(TAG, "  - Verified: ${response.verified}")
            Log.d(TAG, "  - Message: ${response.message}")
        }
    }

    private fun logScanError(exception: Exception) {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.e(TAG, "PASSPORT_SCAN: Error during scan", exception)
            Log.e(TAG, "PASSPORT_SCAN: Error message: ${exception.localizedMessage}")
        }
    }

    /**
     * Extracts a human-readable message from an [HttpException]'s error body. The backend
     * sends JSON errors shaped like {"error":"..."} or {"message":"..."}; fall back to null
     * when the body is empty or unparseable so the caller can use a status-based default.
     */
    private fun readErrorMessage(e: HttpException): String? {
        val raw = try {
            e.response()?.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (raw.isNullOrBlank()) return null
        return try {
            val json = JSONObject(raw)
            val message = when {
                json.has("error") -> json.optString("error")
                json.has("message") -> json.optString("message")
                else -> null
            }
            message?.takeIf { it.isNotBlank() }
        } catch (_: JSONException) {
            null
        }
    }

    private fun logRetryReset() {
        if (Log.isLoggable(TAG, Log.DEBUG)) {
            Log.d(TAG, "PASSPORT_SCAN: Retry pressed - resetting state")
            Log.d(TAG, "  - Clearing old passport info")
            Log.d(TAG, "  - Clearing verification state")
            Log.d(TAG, "  - Reopening camera")
        }
    }

    private fun maskPassportNumber(passportNumber: String?): String {
        if (passportNumber == null) return "null"
        return if (passportNumber.length > 4) {
            passportNumber.take(2) + "****" + passportNumber.takeLast(2)
        } else {
            "****"
        }
    }

    companion object {
        private const val TAG = "PassportScanViewModel"
    }
}
