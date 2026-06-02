package com.example.aero.boardingpass.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.provider.CalendarContract
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.boardingpass.R
import com.example.aero.boardingpass.viewmodel.BoardingPassViewModel
import com.example.aero.core.R as CoreR
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.DividerLine
import com.example.aero.core.ui.KeyValue
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.PrimaryActionButton
import com.example.aero.core.ui.SectionCard
import com.example.aero.core.util.departureMillis
import com.example.aero.core.util.durationMillis
import java.io.File

@Composable
fun BoardingPassRoute(
    bookingReference: String,
    viewModel: BoardingPassViewModel = hiltViewModel()
) {
    LaunchedEffect(bookingReference) {
        viewModel.loadBoardingPass(bookingReference)
    }

    val boardingPassState by viewModel.boardingPassState.collectAsState()
    val pdfFile by viewModel.pdfFile.collectAsState()
    val pdfDownloadState by viewModel.pdfDownloadState.collectAsState()
    val context = LocalContext.current
    val hasHandledPdfSuccess = remember { mutableStateOf(false) }

    LaunchedEffect(pdfDownloadState) {
        when (val state = pdfDownloadState) {
            is UiState.Success -> {
                if (!hasHandledPdfSuccess.value) {
                    hasHandledPdfSuccess.value = true
                    Toast.makeText(context, state.data, Toast.LENGTH_LONG).show()
                    viewModel.resetPdfDownloadState()
                }
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                viewModel.resetPdfDownloadState()
            }
            else -> {}
        }
    }

    when (val state = boardingPassState) {
        is UiState.Success -> {
            val trip = state.data
            val qrBitmap = remember(trip.qrPayload) { viewModel.qrBitmap(trip) }
            BoardingPassScreen(
                flightNumber = trip.flightNumber,
                date = trip.date,
                departureAirport = trip.departureAirport,
                departureCity = trip.departureCity,
                departureTime = trip.departureTime,
                arrivalAirport = trip.arrivalAirport,
                arrivalCity = trip.arrivalCity,
                duration = trip.duration,
                gate = trip.gate ?: stringResource(R.string.unassigned),
                boardingTime = trip.boardingTime ?: stringResource(R.string.unassigned),
                seat = trip.seat ?: stringResource(R.string.unassigned),
                passengerName = trip.passengerName,
                travelClass = trip.travelClass,
                pendingSync = trip.pendingSync,
                qrBitmap = qrBitmap,
                pdfFile = pdfFile,
                isPdfLoading = pdfDownloadState is UiState.Loading,
                onDownloadPdf = { viewModel.downloadPdf(trip) }
            )
        }
        else -> LoadingView()
    }
}

@Composable
fun BoardingPassScreen(
    flightNumber: String,
    date: String,
    departureAirport: String,
    departureCity: String,
    departureTime: String,
    arrivalAirport: String,
    arrivalCity: String,
    duration: String,
    gate: String,
    boardingTime: String,
    seat: String,
    passengerName: String,
    travelClass: String,
    pendingSync: Boolean,
    qrBitmap: Bitmap,
    pdfFile: File?,
    isPdfLoading: Boolean,
    onDownloadPdf: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = { AeroTopBar(stringResource(R.string.check_in)) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(CoreR.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.offline_available),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
            if (pendingSync) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(CoreR.drawable.ic_info),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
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
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            SectionCard {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            KeyValue(
                                stringResource(R.string.flight),
                                flightNumber,
                                labelColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                                valueColor = MaterialTheme.colorScheme.background
                            )
                            Text(
                                stringResource(R.string.boarding),
                                color = MaterialTheme.colorScheme.tertiary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(50))
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BoardingAirport(departureAirport, departureCity)
                            Icon(
                                painter = painterResource(CoreR.drawable.ic_flight_horizontal),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.background,
                                modifier = Modifier.size(36.dp)
                            )
                            BoardingAirport(arrivalAirport, arrivalCity)
                        }
                        Text(
                            duration,
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    KeyValue(stringResource(R.string.gate), gate)
                    KeyValue(stringResource(R.string.boarding), boardingTime)
                    KeyValue(stringResource(R.string.seat), seat)
                }
                DividerLine()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    KeyValue(stringResource(R.string.passenger), passengerName, Modifier.weight(1f))
                    KeyValue(stringResource(R.string.class_label), travelClass, Modifier.weight(1f))
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    stringResource(R.string.scan_at_gate),
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(260.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.boarding_pass_qr_code),
                        modifier = Modifier.size(145.dp)
                    )
                }
                PrimaryActionButton(
                    text = if (isPdfLoading) stringResource(R.string.generating_pdf) else stringResource(R.string.download_pdf),
                    showArrow = false,
                    onClick = onDownloadPdf,
                    enabled = !isPdfLoading
                )

                OutlinedButton(
                    onClick = {
                        addToCalendar(
                            context = context,
                            flightNumber = flightNumber,
                            date = date,
                            departureAirport = departureAirport,
                            arrivalAirport = arrivalAirport,
                            departureTime = departureTime,
                            duration = duration,
                            boardingTime = boardingTime,
                            seat = seat
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(CoreR.drawable.ic_calendar),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            stringResource(R.string.add_to_calendar),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                    }
                }

                if (pdfFile != null) {
                    Text(
                        stringResource(R.string.pdf_generated, pdfFile.name),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardingAirport(code: String, city: String) {
    Column {
        Text(code, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Black)
        Text(city, color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
    }
}

private fun addToCalendar(
    context: Context,
    flightNumber: String,
    date: String,
    departureAirport: String,
    arrivalAirport: String,
    departureTime: String,
    duration: String,
    boardingTime: String,
    seat: String
) {
    try {
        val beginMillis = departureMillis(date, departureTime)
        val endMillis = beginMillis + durationMillis(duration)
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, context.getString(R.string.calendar_title, flightNumber))
            .putExtra(CalendarContract.Events.EVENT_LOCATION, context.getString(R.string.calendar_location, departureAirport, arrivalAirport))
            .putExtra(CalendarContract.Events.DESCRIPTION, context.getString(R.string.calendar_description, boardingTime, seat))
            .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, beginMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(context, context.getString(R.string.calendar_unavailable), Toast.LENGTH_LONG).show()
        }
    } catch (_: Exception) {
        Toast.makeText(context, context.getString(R.string.calendar_unavailable), Toast.LENGTH_LONG).show()
    }
}

