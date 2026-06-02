package com.example.aero.checkin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aero.checkin.repository.CheckInSessionStore
import com.example.aero.core.state.UiState
import com.example.aero.core.entity.Trip
import com.example.aero.core.repository.FlightProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class DetailsReviewViewModel @Inject constructor(
    private val flightProvider: FlightProvider,
    sessionStore: CheckInSessionStore
) : ViewModel() {
    val passportInfo = sessionStore.passportInfo
    val verificationState = sessionStore.verificationState

    private val _tripState = MutableStateFlow<UiState<Trip>?>(null)
    val tripState: StateFlow<UiState<Trip>?> = _tripState.asStateFlow()

    fun loadTrip(bookingReference: String) {
        viewModelScope.launch {
            _tripState.value = UiState.Loading
            flightProvider.observeTrip(bookingReference).collect { trip ->
                if (trip != null) {
                    _tripState.value = UiState.Success(trip)
                }
            }
        }
    }
}
