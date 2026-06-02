package com.example.aero.checkin.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.checkin.R
import com.example.aero.checkin.viewmodel.DetailsReviewViewModel
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.KeyValue
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.PrimaryActionButton
import com.example.aero.core.ui.SectionCard

@Composable
fun DetailsReviewRoute(
    bookingReference: String,
    viewModel: DetailsReviewViewModel = hiltViewModel(),
    onContinue: () -> Unit
) {
    DetailsReviewScreen(
        viewModel = viewModel,
        bookingReference = bookingReference,
        onContinue = onContinue
    )
}

@Composable
fun DetailsReviewScreen(
    viewModel: DetailsReviewViewModel,
    bookingReference: String,
    onContinue: () -> Unit
) {
    LaunchedEffect(bookingReference) {
        viewModel.loadTrip(bookingReference)
    }
    val tripState by viewModel.tripState.collectAsState()
    val passportInfo by viewModel.passportInfo.collectAsState()
    val verificationState by viewModel.verificationState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(verificationState) {
        when (val state = verificationState) {
            is UiState.Error -> Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            else -> {}
        }
    }

    when (tripState) {
        is UiState.Success -> {
            val trip = (tripState as UiState.Success).data
            val successState = verificationState
            // Check if verification actually succeeded and verified flag is true
            val isVerified = successState is UiState.Success && successState.data.verified
            DetailsReviewContent(
                passengerName = passportInfo?.let { "${it.firstName} ${it.lastName}" } ?: trip.passengerName,
                passportNumber = passportInfo?.passportNumber ?: stringResource(R.string.not_scanned),
                nationality = passportInfo?.nationality ?: stringResource(R.string.not_scanned),
                flightNumber = trip.flightNumber,
                route = stringResource(R.string.route_value, trip.departureAirport, trip.arrivalAirport),
                departure = stringResource(R.string.departure_value, trip.date, trip.departureTime),
                passportScanned = passportInfo != null,
                detailsVerified = isVerified,
                verificationMessage = if (successState is UiState.Success) successState.data.message else null,
                isLoading = verificationState is UiState.Loading,
                onContinue = onContinue
            )
        }
        else -> LoadingView()
    }
}

@Composable
private fun DetailsReviewContent(
    passengerName: String,
    passportNumber: String,
    nationality: String,
    flightNumber: String,
    route: String,
    departure: String,
    passportScanned: Boolean,
    detailsVerified: Boolean,
    verificationMessage: String?,
    isLoading: Boolean,
    onContinue: () -> Unit
) {
    Scaffold(
        topBar = { AeroTopBar(stringResource(R.string.review_details)) }
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    stringResource(R.string.confirm_passenger_travel),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                SectionCard {
                    KeyValue(stringResource(R.string.passenger), passengerName)
                    KeyValue(stringResource(R.string.passport), passportNumber)
                    KeyValue(stringResource(R.string.nationality), nationality)
                    if (verificationMessage != null) {
                        Text(
                            verificationMessage,
                            color = if (detailsVerified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    // Show error message if verification failed
                    if (!detailsVerified && passportScanned) {
                        Text(
                            "Passport details do not match this booking. Please scan again.",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                SectionCard {
                    KeyValue(stringResource(R.string.flight), flightNumber)
                    KeyValue(stringResource(R.string.route), route)
                    KeyValue(stringResource(R.string.departure), departure)
                }
                // Only enable Confirm button if verification succeeded
                PrimaryActionButton(
                    text = stringResource(R.string.confirm_details),
                    onClick = onContinue,
                    enabled = detailsVerified
                )
            }
            if (isLoading) {
                LoadingView(Modifier.padding(padding))
            }
        }
    }
}
