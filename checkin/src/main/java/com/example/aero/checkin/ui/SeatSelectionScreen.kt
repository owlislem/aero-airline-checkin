package com.example.aero.checkin.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.checkin.R
import com.example.aero.checkin.viewmodel.SeatSelectionViewModel
import com.example.aero.core.R as CoreR
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.DividerLine
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.SectionCard

@Composable
fun SeatSelectionRoute(
    bookingReference: String,
    viewModel: SeatSelectionViewModel = hiltViewModel(),
    onContinue: () -> Unit
) {
    SeatSelectionScreen(
        viewModel = viewModel,
        bookingReference = bookingReference,
        onContinue = onContinue
    )
}

@Composable
fun SeatSelectionScreen(
    viewModel: SeatSelectionViewModel,
    bookingReference: String,
    onContinue: () -> Unit
) {
    LaunchedEffect(bookingReference) {
        viewModel.loadTrip(bookingReference)
        viewModel.loadSeatMap(bookingReference)
    }

    val tripState by viewModel.tripState.collectAsState()
    val seats by viewModel.seatMap.collectAsState()
    val seatMapState by viewModel.seatMapState.collectAsState()
    val selectedSeat by viewModel.selectedSeat.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(seatMapState) {
        when (val state = seatMapState) {
            is UiState.Error -> Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            else -> {}
        }
    }

    when (tripState) {
        is UiState.Success -> {
            val trip = (tripState as UiState.Success).data
            val displayedSeatNumbers = viewModel.displayedSeatNumbers(seatMapState, seats)
            val selectedSeatLabel = selectedSeat?.let { seat ->
                val seatType = if (viewModel.isPremiumSeat(seat)) {
                    stringResource(R.string.premium)
                } else {
                    stringResource(R.string.standard)
                }
                stringResource(R.string.seat_type_value, seat, seatType)
            } ?: stringResource(R.string.none)

            SeatSelectionContent(
                flightNumber = trip.flightNumber,
                departureAirport = trip.departureAirport,
                departureCity = trip.departureCity,
                arrivalAirport = trip.arrivalAirport,
                arrivalCity = trip.arrivalCity,
                passengerName = trip.passengerName,
                seatNumbers = displayedSeatNumbers,
                occupiedSeatNumbers = viewModel.occupiedSeatNumbers(displayedSeatNumbers),
                premiumSeatNumbers = viewModel.premiumSeatNumbers(displayedSeatNumbers),
                selectedSeat = selectedSeat,
                selectedSeatLabel = selectedSeatLabel,
                isSeatMapLoading = seatMapState is UiState.Loading,
                onSeatSelected = viewModel::selectSeat,
                onContinue = onContinue
            )
        }
        else -> LoadingView()
    }
}

@Composable
private fun SeatSelectionContent(
    flightNumber: String,
    departureAirport: String,
    departureCity: String,
    arrivalAirport: String,
    arrivalCity: String,
    passengerName: String,
    seatNumbers: List<String>,
    occupiedSeatNumbers: Set<String>,
    premiumSeatNumbers: Set<String>,
    selectedSeat: String?,
    selectedSeatLabel: String,
    isSeatMapLoading: Boolean,
    onSeatSelected: (String) -> Unit,
    onContinue: () -> Unit
) {
    Scaffold(
        topBar = { AeroTopBar(stringResource(R.string.check_in)) },
        bottomBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .fillMaxWidth()
            ) {
                DividerLine()
                Row(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 18.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.selected_seat),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            selectedSeatLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = onContinue,
                        enabled = selectedSeat != null,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onBackground
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(stringResource(R.string.confirm_seat), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                FlightStepCard(
                    flightNumber = flightNumber,
                    departureAirport = departureAirport,
                    departureCity = departureCity,
                    arrivalAirport = arrivalAirport,
                    arrivalCity = arrivalCity,
                    passengerName = passengerName,
                    step = stringResource(R.string.step_2_of_4)
                )
                SeatLegend()

                if (isSeatMapLoading) {
                    LoadingView(Modifier.height(300.dp))
                } else {
                    SeatMapCard(
                        seatNumbers = seatNumbers,
                        occupiedSeatNumbers = occupiedSeatNumbers,
                        premiumSeatNumbers = premiumSeatNumbers,
                        selectedSeat = selectedSeat,
                        onSeatSelected = onSeatSelected
                    )
                }
            }
        }
    }
}

@Composable
private fun SeatMapCard(
    seatNumbers: List<String>,
    occupiedSeatNumbers: Set<String>,
    premiumSeatNumbers: Set<String>,
    selectedSeat: String?,
    onSeatSelected: (String) -> Unit
) {
    SectionCard(shape = RoundedCornerShape(40.dp)) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(96.dp)
                .height(48.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    RoundedCornerShape(topStart = 96.dp, topEnd = 96.dp)
                )
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    RoundedCornerShape(topStart = 96.dp, topEnd = 96.dp)
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Icon(
                painter = painterResource(CoreR.drawable.ic_flight_horizontal),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .size(18.dp)
            )
        }
        val grouped = seatNumbers.groupBy {
            it.takeWhile { char: Char -> char.isDigit() }
        }
        Column(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            val sortedRowKeys = grouped.keys.toList().sortedBy { it.toIntOrNull() ?: 0 }
            for (rowKey in sortedRowKeys) {
                val rowSeats = grouped[rowKey].orEmpty()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val firstTwo = rowSeats.take(2)
                        for (seatNumber in firstTwo) {
                            SeatBox(
                                seatNumber = seatNumber,
                                occupied = occupiedSeatNumbers.contains(seatNumber),
                                premium = premiumSeatNumbers.contains(seatNumber),
                                selected = selectedSeat == seatNumber,
                                onSelect = { onSeatSelected(seatNumber) }
                            )
                        }
                    }
                    Text(
                        text = rowKey,
                        modifier = Modifier.width(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val remaining = rowSeats.drop(2)
                        for (seatNumber in remaining) {
                            SeatBox(
                                seatNumber = seatNumber,
                                occupied = occupiedSeatNumbers.contains(seatNumber),
                                premium = premiumSeatNumbers.contains(seatNumber),
                                selected = selectedSeat == seatNumber,
                                onSelect = { onSeatSelected(seatNumber) }
                            )
                        }
                    }
                }
                if (rowKey == "2") DividerLine()
            }
        }
    }
}

@Composable
private fun FlightStepCard(
    flightNumber: String,
    departureAirport: String,
    departureCity: String,
    arrivalAirport: String,
    arrivalCity: String,
    passengerName: String,
    step: String
) {
    SectionCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.flight_number, flightNumber), fontWeight = FontWeight.Bold)
            Text(step, fontWeight = FontWeight.Bold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AirportMini(departureAirport, departureCity)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(44.dp).height(3.dp).background(MaterialTheme.colorScheme.tertiary))
                Icon(
                    painter = painterResource(CoreR.drawable.ic_flight_horizontal),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
                Box(Modifier.width(44.dp).height(3.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)))
            }
            AirportMini(arrivalAirport, arrivalCity)
        }
        DividerLine()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.passenger))
            Text(passengerName, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AirportMini(code: String, city: String) {
    Column {
        Text(
            code,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(city, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SeatLegend() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                LegendItem(
                    stringResource(R.string.available),
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.outline
                )
                LegendItem(stringResource(R.string.premium), PremiumGold, PremiumGold)
                LegendItem(
                    stringResource(R.string.occupied),
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            }
            Row(horizontalArrangement = Arrangement.Center) {
                LegendItem(
                    stringResource(R.string.selected),
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, fill: Color, border: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(18.dp)
                .background(fill, RoundedCornerShape(5.dp))
                .border(1.dp, border, RoundedCornerShape(5.dp))
        )
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

private val PremiumGold = Color(0xFFFFD700)

@Composable
private fun SeatBox(
    seatNumber: String,
    occupied: Boolean,
    premium: Boolean,
    selected: Boolean,
    onSelect: () -> Unit
) {
    val fill = when {
        selected -> MaterialTheme.colorScheme.tertiary
        occupied -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        premium -> PremiumGold
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when {
        selected -> MaterialTheme.colorScheme.primary
        !premium && !occupied -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        else -> fill
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(fill)
            .border(if (selected) 2.dp else 1.dp, border, RoundedCornerShape(8.dp))
            .padding(if (selected) 2.dp else 0.dp)
            .clickable(enabled = !occupied) { onSelect() },
        contentAlignment = Alignment.Center
    ) {
        when {
            selected -> Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.size(18.dp)
            )
            occupied -> Icon(
                Icons.Default.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp)
            )
            else -> Text(
                seatNumber,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
