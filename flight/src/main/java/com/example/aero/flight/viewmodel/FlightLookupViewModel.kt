package com.example.aero.flight.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aero.core.ERROR_MESSAGE
import com.example.aero.core.state.UiState
import com.example.aero.core.entity.Trip
import com.example.aero.flight.repository.FlightRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

@HiltViewModel
class FlightLookupViewModel @Inject constructor(
    private val repository: FlightRepository
) : ViewModel() {
    private val _lookupState = MutableStateFlow<UiState<Trip>?>(null)
    val lookupState: StateFlow<UiState<Trip>?> = _lookupState.asStateFlow()

    fun lookup(bookingReference: String, lastName: String) {
        if (bookingReference.isBlank() || lastName.isBlank()) {
            _lookupState.value = UiState.Error(ERROR_MESSAGE)
            return
        }
        viewModelScope.launch {
            _lookupState.value = UiState.Loading
            try {
                val trip = repository.lookupBooking(bookingReference, lastName)
                _lookupState.value = UiState.Success(trip)
            } catch (e: Exception) {
                val message = when (e) {
                    is HttpException -> {
                        if (e.code() == 404) "Flight not found. Please check your details."
                        else "Server error (${e.code()})"
                    }
                    else -> ERROR_MESSAGE
                }
                _lookupState.value = UiState.Error(message)
            }
        }
    }

    fun resetLookupState() {
        _lookupState.value = null
    }
}
