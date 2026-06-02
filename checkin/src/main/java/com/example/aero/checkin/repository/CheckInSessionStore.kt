package com.example.aero.checkin.repository

import com.example.aero.checkin.entity.MEAL_NONE
import com.example.aero.checkin.entity.PassportInfo
import com.example.aero.checkin.entity.PassportVerificationResponse
import com.example.aero.checkin.entity.Seat
import com.example.aero.core.state.UiState
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class CheckInSessionStore @Inject constructor() {
    private val _passportInfo = MutableStateFlow<PassportInfo?>(null)
    val passportInfo: StateFlow<PassportInfo?> = _passportInfo.asStateFlow()

    private val _verificationState = MutableStateFlow<UiState<PassportVerificationResponse>?>(null)
    val verificationState: StateFlow<UiState<PassportVerificationResponse>?> = _verificationState.asStateFlow()

    private val _seatMap = MutableStateFlow<List<Seat>>(emptyList())
    val seatMap: StateFlow<List<Seat>> = _seatMap.asStateFlow()

    private val _seatMapState = MutableStateFlow<UiState<List<Seat>>?>(null)
    val seatMapState: StateFlow<UiState<List<Seat>>?> = _seatMapState.asStateFlow()

    private val _selectedSeat = MutableStateFlow<String?>(null)
    val selectedSeat: StateFlow<String?> = _selectedSeat.asStateFlow()

    private val _carryOnBags = MutableStateFlow(1)
    val carryOnBags: StateFlow<Int> = _carryOnBags.asStateFlow()

    private val _checkedBags = MutableStateFlow(0)
    val checkedBags: StateFlow<Int> = _checkedBags.asStateFlow()

    private val _mealPreference = MutableStateFlow(MEAL_NONE)
    val mealPreference: StateFlow<String> = _mealPreference.asStateFlow()

    private val _wheelchair = MutableStateFlow(false)
    val wheelchair: StateFlow<Boolean> = _wheelchair.asStateFlow()

    private val _hearingVisual = MutableStateFlow(false)
    val hearingVisual: StateFlow<Boolean> = _hearingVisual.asStateFlow()

    private val _infant = MutableStateFlow(false)
    val infant: StateFlow<Boolean> = _infant.asStateFlow()

    private val _pet = MutableStateFlow(false)
    val pet: StateFlow<Boolean> = _pet.asStateFlow()

    fun setPassportInfo(value: PassportInfo?) {
        _passportInfo.value = value
    }

    fun setVerificationState(value: UiState<PassportVerificationResponse>?) {
        _verificationState.value = value
    }

    fun setSeatMap(value: List<Seat>) {
        _seatMap.value = value
    }

    fun setSeatMapState(value: UiState<List<Seat>>?) {
        _seatMapState.value = value
    }

    fun selectSeat(value: String) {
        _selectedSeat.value = value
    }

    fun updateCarryOn(delta: Int) {
        _carryOnBags.value = (_carryOnBags.value + delta).coerceIn(0, 2)
    }

    fun updateChecked(delta: Int) {
        _checkedBags.value = (_checkedBags.value + delta).coerceIn(0, 5)
    }

    fun setMeal(value: String) {
        _mealPreference.value = value
    }

    fun setWheelchair(value: Boolean) {
        _wheelchair.value = value
    }

    fun setHearingVisual(value: Boolean) {
        _hearingVisual.value = value
    }

    fun setInfant(value: Boolean) {
        _infant.value = value
    }

    fun setPet(value: Boolean) {
        _pet.value = value
    }
}
