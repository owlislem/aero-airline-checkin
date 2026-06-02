package com.example.aero.boardingpass.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.graphics.Bitmap
import com.example.aero.boardingpass.util.QrCodeGenerator
import com.example.aero.boardingpass.repository.BoardingPassRepository
import com.example.aero.core.entity.Trip
import com.example.aero.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class BoardingPassViewModel @Inject constructor(
    private val repository: BoardingPassRepository,
    private val qrCodeGenerator: QrCodeGenerator
) : ViewModel() {
    private val _boardingPassState = MutableStateFlow<UiState<Trip>?>(null)
    val boardingPassState: StateFlow<UiState<Trip>?> = _boardingPassState.asStateFlow()

    private val _pdfFile = MutableStateFlow<File?>(null)
    val pdfFile: StateFlow<File?> = _pdfFile.asStateFlow()

    private val _pdfDownloadState = MutableStateFlow<UiState<String>?>(null)
    val pdfDownloadState: StateFlow<UiState<String>?> = _pdfDownloadState.asStateFlow()

    fun loadBoardingPass(bookingReference: String) {
        viewModelScope.launch {
            _boardingPassState.value = UiState.Loading
            repository.observeBoardingPass(bookingReference).collect { trip ->
                if (trip != null) {
                    _boardingPassState.value = UiState.Success(trip)
                }
            }
        }
    }

    fun refresh(bookingReference: String) {
        viewModelScope.launch {
            repository.refreshBoardingPass(bookingReference)
        }
    }

    fun downloadPdf(trip: Trip) {
        viewModelScope.launch {
            _pdfDownloadState.value = UiState.Loading
            try {
                val file = repository.downloadPdf(trip)
                _pdfFile.value = file
                _pdfDownloadState.value = UiState.Success("PDF saved to Downloads")
            } catch (e: Exception) {
                _pdfDownloadState.value = UiState.Error(e.localizedMessage ?: "Download failed")
            }
        }
    }

    fun resetPdfDownloadState() {
        _pdfDownloadState.value = null
    }

    fun qrBitmap(trip: Trip): Bitmap =
        qrCodeGenerator.generate(trip.qrPayload ?: "AERO|${trip.bookingReference}|${trip.flightNumber}")
}
