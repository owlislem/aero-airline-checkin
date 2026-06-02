package com.example.aero.flight.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aero.core.R as CoreR
import com.example.aero.core.ui.KeyValue
import com.example.aero.flight.R

@Composable
fun TripCard(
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
    seat: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondary)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                KeyValue(
                    stringResource(R.string.flight),
                    flightNumber,
                    Modifier.weight(1f),
                    labelColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f),
                    valueColor = MaterialTheme.colorScheme.onSecondary
                )
                KeyValue(
                    stringResource(R.string.date),
                    date,
                    Modifier.weight(1f),
                    labelColor = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f),
                    valueColor = MaterialTheme.colorScheme.onSecondary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AirportBlock(departureAirport, departureCity, departureTime, Alignment.Start)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(CoreR.drawable.ic_flight_horizontal),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surface, CircleShape)
                            .padding(10.dp)
                            .size(28.dp)
                    )
                    Text(
                        duration,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
                AirportBlock(arrivalAirport, arrivalCity, arrivalTime, Alignment.End)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).background(MaterialTheme.colorScheme.background, CircleShape))
                Box(Modifier.weight(1f).height(1.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)))
                Box(Modifier.size(18.dp).background(MaterialTheme.colorScheme.background, CircleShape))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                KeyValue(stringResource(R.string.passenger), passengerName, Modifier.weight(1f))
                Spacer(Modifier.width(16.dp))
                KeyValue(stringResource(R.string.seat), seat ?: stringResource(R.string.unassigned), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun AirportBlock(code: String, city: String, time: String, alignment: Alignment.Horizontal) {
    Column(horizontalAlignment = alignment) {
        Text(code, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        Text(city, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(time, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
