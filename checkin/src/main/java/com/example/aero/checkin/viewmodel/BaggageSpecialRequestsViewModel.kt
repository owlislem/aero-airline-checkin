package com.example.aero.checkin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aero.checkin.entity.CheckInSelection
import com.example.aero.checkin.entity.MEAL_GLUTEN_FREE
import com.example.aero.checkin.entity.MEAL_HALAL
import com.example.aero.checkin.entity.MEAL_NONE
import com.example.aero.checkin.entity.MEAL_VEGETARIAN
import com.example.aero.checkin.repository.CheckInRepository
import com.example.aero.checkin.repository.CheckInSessionStore
import com.example.aero.checkin.workmanager.SyncRepository
import com.example.aero.core.state.UiState
import com.example.aero.core.entity.Trip
import com.example.aero.core.ERROR_MESSAGE
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class BaggageSpecialRequestsViewModel @Inject constructor(
    private val repository: CheckInRepository,
    private val sessionStore: CheckInSessionStore,
    private val syncRepository: SyncRepository
) : ViewModel() {
    val carryOnBags = sessionStore.carryOnBags
    val checkedBags = sessionStore.checkedBags
    val mealPreference = sessionStore.mealPreference
    val wheelchair = sessionStore.wheelchair
    val hearingVisual = sessionStore.hearingVisual
    val infant = sessionStore.infant
    val pet = sessionStore.pet

    // Meal constants for UI
    val mealNone = MEAL_NONE
    val mealVegetarian = MEAL_VEGETARIAN
    val mealHalal = MEAL_HALAL
    val mealGlutenFree = MEAL_GLUTEN_FREE

    private val _completionState = MutableStateFlow<UiState<Trip>?>(null)
    val completionState: StateFlow<UiState<Trip>?> = _completionState.asStateFlow()

    fun updateCarryOn(delta: Int) = sessionStore.updateCarryOn(delta)

    fun updateChecked(delta: Int) = sessionStore.updateChecked(delta)

    fun setMeal(value: String) = sessionStore.setMeal(value)

    fun setWheelchair(value: Boolean) = sessionStore.setWheelchair(value)

    fun setHearingVisual(value: Boolean) = sessionStore.setHearingVisual(value)

    fun setInfant(value: Boolean) = sessionStore.setInfant(value)

    fun setPet(value: Boolean) = sessionStore.setPet(value)

    fun completeCheckIn(bookingReference: String) {
        val passport = sessionStore.passportInfo.value ?: return
        val seat = sessionStore.selectedSeat.value ?: return
        val selection = CheckInSelection(
            seatNumber = seat,
            carryOnBags = sessionStore.carryOnBags.value,
            checkedBags = sessionStore.checkedBags.value,
            mealPreference = sessionStore.mealPreference.value,
            wheelchairAssistance = wheelchair.value,
            hearingVisualAssistance = hearingVisual.value,
            infantOnLap = infant.value,
            petInCabin = pet.value
        )
        viewModelScope.launch {
            _completionState.value = UiState.Loading
            try {
                val trip = repository.completeCheckIn(bookingReference, passport, selection)
                syncRepository.scheduleSync()
                _completionState.value = UiState.Success(trip)
            } catch (e: Exception) {
                _completionState.value = UiState.Error(
                    e.localizedMessage ?: ERROR_MESSAGE
                )
            }
        }
    }
}
