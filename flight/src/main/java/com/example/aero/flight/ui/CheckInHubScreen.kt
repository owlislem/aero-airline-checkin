package com.example.aero.flight.ui

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.core.R as CoreR
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.PrimaryActionButton
import com.example.aero.core.ui.SectionCard
import com.example.aero.core.ui.StatusPill
import com.example.aero.core.util.departureMillis
import com.example.aero.core.util.durationMillis
import com.example.aero.flight.R
import com.example.aero.flight.ui.components.FlightDetailsDialog
import com.example.aero.flight.ui.components.TripCard
import com.example.aero.flight.viewmodel.CheckInHubViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun CheckInHubRoute(
    bookingReference: String,
    viewModel: CheckInHubViewModel = hiltViewModel(),
    onStartCheckIn: () -> Unit,
    onBoardingPass: () -> Unit
) {
    LaunchedEffect(bookingReference) {
        viewModel.loadTrip(bookingReference)
    }
    val tripState by viewModel.tripState.collectAsState()

    when (val state = tripState) {
        is UiState.Success -> {
            val trip = state.data
            CheckInHubScreen(
                bookingReference = trip.bookingReference,
                flightNumber = trip.flightNumber,
                date = trip.date,
                departureAirport = trip.departureAirport,
                departureCity = trip.departureCity,
                departureTime = trip.departureTime,
                arrivalAirport = trip.arrivalAirport,
                arrivalCity = trip.arrivalCity,
                arrivalTime = trip.arrivalTime,
                duration = trip.duration,
                passengerName = trip.passengerName,
                seat = trip.seat,
                travelClass = trip.travelClass,
                gate = trip.gate,
                boardingTime = trip.boardingTime,
                checkInOpen = trip.checkInOpen,
                isCheckedIn = trip.isCheckedIn,
                pendingSync = trip.pendingSync,
                onStartCheckIn = onStartCheckIn,
                onBoardingPass = onBoardingPass
            )
        }
        else -> LoadingView()
    }
}

@Composable
fun CheckInHubScreen(
    bookingReference: String,
    flightNumber: String,
    date: String,
    departureAirport: String,
    departureCity: String,
    departureTime: String,
    arrivalAirport: String,
    arrivalCity: String,
    arrivalTime: String,
    duration: String,
    passengerName: String,
    seat: String?,
    travelClass: String,
    gate: String?,
    boardingTime: String?,
    checkInOpen: Boolean,
    isCheckedIn: Boolean,
    pendingSync: Boolean,
    onStartCheckIn: () -> Unit,
    onBoardingPass: () -> Unit
) {
    val context = LocalContext.current
    var showDetails by rememberSaveable { mutableStateOf(false) }
    val canStartCheckIn = isCheckedIn || checkInOpen

    Scaffold(
        topBar = { AeroTopBar(stringResource(R.string.check_in)) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StatusPill(
                if (isCheckedIn) {
                    stringResource(R.string.check_in_completed)
                } else if (checkInOpen) {
                    stringResource(R.string.check_in_open)
                } else {
                    stringResource(R.string.check_in_not_open)
                }
            )
            TripCard(
                flightNumber = flightNumber,
                date = date,
                departureAirport = departureAirport,
                departureCity = departureCity,
                departureTime = departureTime,
                arrivalAirport = arrivalAirport,
                arrivalCity = arrivalCity,
                arrivalTime = arrivalTime,
                duration = duration,
                passengerName = passengerName,
                seat = seat
            )
            if (pendingSync) {
                SectionCard(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(CoreR.drawable.ic_info),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                stringResource(R.string.pending_sync),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                stringResource(R.string.pending_sync_message),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            PrimaryActionButton(
                text = if (isCheckedIn) {
                    stringResource(R.string.view_boarding_pass)
                } else if (checkInOpen) {
                    stringResource(R.string.start_check_in)
                } else {
                    stringResource(R.string.check_in_not_open)
                },
                enabled = canStartCheckIn,
                onClick = { if (isCheckedIn) onBoardingPass() else onStartCheckIn() }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                SectionCard(modifier = Modifier.weight(1f), onClick = { showDetails = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(CoreR.drawable.ic_info),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(stringResource(R.string.view_details), fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                    }
                }
                SectionCard(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        addTripToCalendar(
                            context = context,
                            bookingReference = bookingReference,
                            flightNumber = flightNumber,
                            date = date,
                            departureTime = departureTime,
                            duration = duration,
                            departureAirport = departureAirport,
                            arrivalAirport = arrivalAirport,
                            gate = gate
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calender),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(stringResource(R.string.add_to_calendar), fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showDetails) {
        FlightDetailsDialog(
            departureAirport = departureAirport,
            arrivalAirport = arrivalAirport,
            departureCity = departureCity,
            arrivalCity = arrivalCity,
            date = date,
            departureTime = departureTime,
            arrivalTime = arrivalTime,
            travelClass = travelClass,
            gate = gate,
            boardingTime = boardingTime,
            onDismiss = { showDetails = false }
        )
    }
}

private fun addTripToCalendar(
    context: Context,
    bookingReference: String,
    flightNumber: String,
    date: String,
    departureTime: String,
    duration: String,
    departureAirport: String,
    arrivalAirport: String,
    gate: String?
) {
    val beginMillis = departureMillis(date, departureTime)
    val endMillis = beginMillis + durationMillis(duration)
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, context.getString(R.string.calendar_title, flightNumber))
        putExtra(
            CalendarContract.Events.EVENT_LOCATION,
            context.getString(R.string.calendar_location, departureAirport, gate ?: "")
        )
        putExtra(
            CalendarContract.Events.DESCRIPTION,
            context.getString(
                R.string.calendar_description,
                bookingReference,
                departureAirport,
                arrivalAirport
            )
        )
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginMillis)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, context.getString(R.string.calendar_unavailable), Toast.LENGTH_LONG).show()
    }
}

