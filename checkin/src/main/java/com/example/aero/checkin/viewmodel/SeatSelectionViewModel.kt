package com.example.aero.checkin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aero.checkin.entity.Seat
import com.example.aero.checkin.repository.CheckInRepository
import com.example.aero.checkin.repository.CheckInSessionStore
import com.example.aero.core.state.UiState
import com.example.aero.core.entity.Trip
import com.example.aero.core.repository.FlightProvider
import com.example.aero.core.ERROR_MESSAGE
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class SeatSelectionViewModel @Inject constructor(
    private val repository: CheckInRepository,
    private val flightProvider: FlightProvider,
    private val sessionStore: CheckInSessionStore
) : ViewModel() {
    val seatMap = sessionStore.seatMap
    val seatMapState = sessionStore.seatMapState
    val selectedSeat = sessionStore.selectedSeat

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

    fun loadSeatMap(bookingReference: String) {
        viewModelScope.launch {
            sessionStore.setSeatMapState(UiState.Loading)
            try {
                val seats = repository.getSeatMap(bookingReference)
                sessionStore.setSeatMap(seats)
                sessionStore.setSeatMapState(UiState.Success(seats))
            } catch (e: Exception) {
                sessionStore.setSeatMapState(
                    UiState.Error(e.localizedMessage ?: ERROR_MESSAGE)
                )
            }
        }
    }

    fun selectSeat(seatNumber: String) {
        sessionStore.selectSeat(seatNumber)
    }

    fun displayedSeatNumbers(seatMapState: UiState<List<Seat>>?, seats: List<Seat>): List<String> {
        return if (seatMapState is UiState.Success) {
            seats.map { it.seatNumber }
        } else {
            emptyList()
        }
    }

    fun occupiedSeatNumbers(displayedSeatNumbers: List<String>): Set<String> {
        val seats = seatMap.value
        return seats.filter { it.status == "OCCUPIED" }.map { it.seatNumber }.toSet()
    }

    fun premiumSeatNumbers(displayedSeatNumbers: List<String>): Set<String> {
        val seats = seatMap.value
        return seats.filter { it.type == "PREMIUM" }.map { it.seatNumber }.toSet()
    }

    fun isPremiumSeat(seatNumber: String): Boolean {
        return seatMap.value.any { it.seatNumber == seatNumber && it.type == "PREMIUM" }
    }
}
