package com.example.aero.flight.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.core.R as CoreR
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.LabeledTextField
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.PrimaryActionButton
import com.example.aero.core.ui.SectionCard
import com.example.aero.flight.R
import com.example.aero.flight.ui.components.LogoutConfirmationDialog
import com.example.aero.flight.viewmodel.FlightLookupViewModel

@Composable
fun FlightLookupRoute(
    viewModel: FlightLookupViewModel = hiltViewModel(),
    onLogout: () -> Unit = {},
    onFlightFound: (String) -> Unit
) {
    val lookupState by viewModel.lookupState.collectAsState()
    var bookingReference by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    val canLookup = bookingReference.isNotBlank() && lastName.isNotBlank()
    val context = LocalContext.current

    LaunchedEffect(lookupState) {
        when (val state = lookupState) {
            is UiState.Success -> {
                onFlightFound(state.data.bookingReference)
                viewModel.resetLookupState()
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    FlightLookupScreen(
        isLoading = lookupState is UiState.Loading,
        bookingReference = bookingReference,
        lastName = lastName,
        canLookup = canLookup,
        onBookingReferenceChange = { bookingReference = it },
        onLastNameChange = { lastName = it },
        onLookup = { viewModel.lookup(bookingReference, lastName) },
        onLogout = onLogout
    )
}

@Composable
fun FlightLookupScreen(
    isLoading: Boolean,
    bookingReference: String,
    lastName: String,
    canLookup: Boolean,
    onBookingReferenceChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onLookup: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AeroTopBar(
                title = stringResource(R.string.check_in),
                action = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (showLogoutDialog) {
            LogoutConfirmationDialog(
                onDismiss = { showLogoutDialog = false },
                onConfirm = {
                    showLogoutDialog = false
                    onLogout()
                }
            )
        }

        Box(Modifier.fillMaxSize()) {
            FlightLookupForm(
                padding = padding,
                bookingReference = bookingReference,
                lastName = lastName,
                canLookup = canLookup,
                onBookingReferenceChange = onBookingReferenceChange,
                onLastNameChange = onLastNameChange,
                onLookup = onLookup
            )
            if (isLoading) {
                LoadingView(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun FlightLookupForm(
    padding: PaddingValues,
    bookingReference: String,
    lastName: String,
    canLookup: Boolean,
    onBookingReferenceChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onLookup: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.background),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentScale = ContentScale.Crop,
                alpha = 0.74f
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.find_your_flight),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Black
                )
                Text(
                    stringResource(R.string.find_your_flight_subtitle),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        SectionCard(modifier = Modifier.padding(24.dp)) {
            LabeledTextField(
                label = stringResource(R.string.booking_reference),
                value = bookingReference,
                placeholder = stringResource(R.string.booking_reference_placeholder),
                leadingIcon = R.drawable.ic_ticket,
                onValueChange = onBookingReferenceChange
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Icon(
                    painter = painterResource(CoreR.drawable.ic_info),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    stringResource(R.string.booking_reference_help),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LabeledTextField(
                label = stringResource(R.string.last_name),
                value = lastName,
                placeholder = stringResource(R.string.last_name_placeholder),
                leadingIconVector = Icons.Default.Person,
                onValueChange = onLastNameChange
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)))

            PrimaryActionButton(
                text = stringResource(R.string.retrieve_flight),
                onClick = onLookup
            )
        }

        Spacer(Modifier.height(30.dp))
    }
}
