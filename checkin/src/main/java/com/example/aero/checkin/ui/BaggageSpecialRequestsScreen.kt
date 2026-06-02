package com.example.aero.checkin.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.checkin.R
import com.example.aero.checkin.viewmodel.BaggageSpecialRequestsViewModel
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.AeroTopBar
import com.example.aero.core.ui.DividerLine
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.SectionCard

@Composable
fun BaggageSpecialRequestsRoute(
    bookingReference: String,
    viewModel: BaggageSpecialRequestsViewModel = hiltViewModel(),
    onComplete: () -> Unit
) {
    BaggageSpecialRequestsScreen(
        viewModel = viewModel,
        bookingReference = bookingReference,
        onComplete = onComplete
    )
}

@Composable
fun BaggageSpecialRequestsScreen(
    viewModel: BaggageSpecialRequestsViewModel,
    bookingReference: String,
    onComplete: () -> Unit
) {
    val carryOn by viewModel.carryOnBags.collectAsState()
    val checked by viewModel.checkedBags.collectAsState()
    val meal by viewModel.mealPreference.collectAsState()
    val wheelchair by viewModel.wheelchair.collectAsState()
    val hearingVisual by viewModel.hearingVisual.collectAsState()
    val infant by viewModel.infant.collectAsState()
    val pet by viewModel.pet.collectAsState()
    val completionState by viewModel.completionState.collectAsState()
    val context = LocalContext.current
    var hasHandledSuccess by remember { mutableStateOf(false) }

    LaunchedEffect(completionState) {
        when (val state = completionState) {
            is UiState.Success -> {
                if (!hasHandledSuccess) {
                    hasHandledSuccess = true
                    onComplete()
                }
            }
            is UiState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                hasHandledSuccess = false
            }
            else -> {}
        }
    }

    val mealOptions = listOf(
        viewModel.mealNone to stringResource(R.string.meal_no_special),
        viewModel.mealVegetarian to stringResource(R.string.meal_vegetarian),
        viewModel.mealHalal to stringResource(R.string.meal_halal),
        viewModel.mealGlutenFree to stringResource(R.string.meal_gluten_free)
    )

    val contentPadding = 24.dp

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
                        .padding(18.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Button(
                        onClick = { viewModel.completeCheckIn(bookingReference) },
                        modifier = Modifier.weight(0.8f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(stringResource(R.string.skip), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.completeCheckIn(bookingReference) },
                        modifier = Modifier.weight(1.8f).height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(stringResource(R.string.complete_check_in), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize()) {
            BaggageSpecialRequestsForm(
                    padding = padding,
                    contentPadding = contentPadding,
                    carryOn = carryOn,
                    checked = checked,
                    meal = meal,
                    mealOptions = mealOptions,
                    wheelchair = wheelchair,
                    hearingVisual = hearingVisual,
                    infant = infant,
                    pet = pet,
                    onCarryOnChange = viewModel::updateCarryOn,
                    onCheckedChange = viewModel::updateChecked,
                    onMealSelected = viewModel::setMeal,
                    onWheelchairChange = viewModel::setWheelchair,
                    onHearingVisualChange = viewModel::setHearingVisual,
                    onInfantChange = viewModel::setInfant,
                    onPetChange = viewModel::setPet
                )
            if (completionState is UiState.Loading) {
                LoadingView(Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun BaggageSpecialRequestsForm(
    padding: PaddingValues,
    contentPadding: Dp,
    carryOn: Int,
    checked: Int,
    meal: String,
    mealOptions: List<Pair<String, String>>,
    wheelchair: Boolean,
    hearingVisual: Boolean,
    infant: Boolean,
    pet: Boolean,
    onCarryOnChange: (Int) -> Unit,
    onCheckedChange: (Int) -> Unit,
    onMealSelected: (String) -> Unit,
    onWheelchairChange: (Boolean) -> Unit,
    onHearingVisualChange: (Boolean) -> Unit,
    onInfantChange: (Boolean) -> Unit,
    onPetChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(padding)
            .padding(contentPadding)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.step_3_of_4),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                stringResource(R.string.baggage_extras),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(0.75f)
                    .height(5.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
            )
        }
        Text(
            stringResource(R.string.baggage_special_requests),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            stringResource(R.string.baggage_special_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SectionCard {
            SectionTitle(R.drawable.ic_baggage, stringResource(R.string.baggage_declaration))
            DividerLine()
            CounterRow(
                stringResource(R.string.carry_on_bag),
                stringResource(R.string.carry_on_bag_subtitle),
                carryOn,
                onCarryOnChange
            )
            CounterRow(
                stringResource(R.string.checked_bag),
                stringResource(R.string.checked_bag_subtitle),
                checked,
                onCheckedChange
            )
        }

        SectionCard {
            SectionTitle(R.drawable.ic_restaurant, stringResource(R.string.dietary_requirements))
            DividerLine()
            var mealExpanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(
                    onClick = { mealExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            mealOptions.firstOrNull { it.first == meal }?.second ?: meal,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                DropdownMenu(expanded = mealExpanded, onDismissRequest = { mealExpanded = false }) {
                    mealOptions.forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                onMealSelected(value)
                                mealExpanded = false
                            }
                        )
                    }
                }
            }
        }

        SectionCard {
            SectionTitle(R.drawable.ic_accessible, stringResource(R.string.special_assistance))
            DividerLine()
            CheckRow(
                stringResource(R.string.wheelchair_assistance),
                stringResource(R.string.wheelchair_assistance_subtitle),
                wheelchair,
                onWheelchairChange
            )
            CheckRow(
                stringResource(R.string.hearing_visual_impairment),
                stringResource(R.string.hearing_visual_impairment_subtitle),
                hearingVisual,
                onHearingVisualChange
            )
        }

        SectionCard {
            SectionTitle(R.drawable.ic_pets, stringResource(R.string.infants_pets))
            DividerLine()
            CheckRow(
                stringResource(R.string.infant_on_lap),
                stringResource(R.string.infant_on_lap_subtitle),
                infant,
                onInfantChange,
                R.drawable.ic_child_care
            )
            CheckRow(
                stringResource(R.string.pet_in_cabin),
                stringResource(R.string.pet_in_cabin_subtitle),
                pet,
                onPetChange,
                R.drawable.ic_pets
            )
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun CounterRow(title: String, subtitle: String, value: Int, onDelta: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        StepperButton(
            icon = {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = stringResource(R.string.decrease),
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = { onDelta(-1) }
        )
        Text(
            value.toString(),
            modifier = Modifier.width(34.dp),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        StepperButton(
            icon = {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.increase),
                    modifier = Modifier.size(18.dp)
                )
            },
            onClick = { onDelta(1) }
        )
    }
}

@Composable
private fun StepperButton(icon: @Composable () -> Unit, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), CircleShape)
    ) {
        icon()
    }
}

@Composable
private fun CheckRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    icon: Int? = null
) {
    if (icon != null) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(title, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            Checkbox(checked = checked, onCheckedChange = onChecked)
        }
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Column(Modifier.weight(1f).padding(top = 10.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionTitle(icon: Int, title: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
