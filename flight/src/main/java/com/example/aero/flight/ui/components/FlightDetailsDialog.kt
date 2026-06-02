package com.example.aero.flight.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aero.core.ui.KeyValue
import com.example.aero.flight.R

@Composable
fun FlightDetailsDialog(
    departureAirport: String,
    arrivalAirport: String,
    departureCity: String,
    arrivalCity: String,
    date: String,
    departureTime: String,
    arrivalTime: String,
    travelClass: String,
    gate: String?,
    boardingTime: String?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
        title = {
            Text(
                stringResource(R.string.flight_details),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                KeyValue(stringResource(R.string.route), stringResource(R.string.route_airports_value, departureAirport, arrivalAirport))
                KeyValue(stringResource(R.string.departure), stringResource(R.string.departure_details_value, departureCity, date, departureTime))
                KeyValue(stringResource(R.string.arrival), stringResource(R.string.arrival_details_value, arrivalCity, arrivalTime))
                KeyValue(stringResource(R.string.class_label), travelClass)
                KeyValue(stringResource(R.string.gate), gate ?: stringResource(R.string.unassigned))
                KeyValue(stringResource(R.string.boarding_time), boardingTime ?: stringResource(R.string.unassigned))
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}
