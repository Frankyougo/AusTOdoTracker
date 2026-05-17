package com.austodotracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.austodotracker.app.data.displayName
import com.austodotracker.app.viewmodel.TripViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntryScreen(viewModel: TripViewModel, onSaved: () -> Unit, onBack: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val vehicles by viewModel.vehicles.collectAsState()
    val selectedVehicle by viewModel.selectedVehicle.collectAsState()

    var selectedDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var tripVehicleRego by remember(selectedVehicle) { mutableStateOf(selectedVehicle?.rego ?: "") }
    var vehicleMenuExpanded by remember { mutableStateOf(false) }
    var startOdo by remember { mutableStateOf("") }
    var endOdo by remember { mutableStateOf("") }
    var tripType by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var clientProject by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var purposeExpanded by remember { mutableStateOf(false) }

    val purposeOptions = listOf("Networking Meeting", "Client Meeting", "Site Visit", "Video Production (Shoot)", "Other")
    val startInt = startOdo.toIntOrNull()
    val endInt = endOdo.toIntOrNull()
    val distance = if (startInt != null && endInt != null && endInt > startInt) endInt - startInt else null
    val isValid = startInt != null && endInt != null && endInt >= startInt && tripType.isNotBlank() &&
            (tripType == "personal" || (purpose.isNotBlank() && destination.isNotBlank()))

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Manual Trip Entry") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Enter trip details manually", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(value = dateFormat.format(Date(selectedDateMillis)), onValueChange = {},
                readOnly = true, label = { Text("Date") },
                trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.CalendarMonth, contentDescription = "Pick date") } },
                modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = vehicleMenuExpanded, onExpandedChange = { vehicleMenuExpanded = it }) {
                OutlinedTextField(
                    value = if (tripVehicleRego.isNotBlank()) tripVehicleRego else "No vehicle selected",
                    onValueChange = {}, readOnly = true, label = { Text("Vehicle") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleMenuExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor())
                ExposedDropdownMenu(expanded = vehicleMenuExpanded, onDismissRequest = { vehicleMenuExpanded = false }) {
                    vehicles.forEach { vehicle ->
                        DropdownMenuItem(text = { Text(vehicle.displayName()) },
                            onClick = { tripVehicleRego = vehicle.rego; vehicleMenuExpanded = false })
                    }
                    if (vehicles.isEmpty()) {
                        DropdownMenuItem(text = { Text("No vehicles — add one from home screen") },
                            onClick = { vehicleMenuExpanded = false }, enabled = false)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = startOdo,
                    onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) startOdo = it },
                    label = { Text("Start (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f), singleLine = true, isError = startOdo.isNotEmpty() && startInt == null)
                OutlinedTextField(value = endOdo,
                    onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) endOdo = it },
                    label = { Text("End (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f), singleLine = true,
                    isError = endOdo.isNotEmpty() && (endInt == null || (startInt != null && endInt < startInt)))
            }

            distance?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                    Text("Distance: $it km", modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }

            HorizontalDivider()
            Text("Trip Type", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(selected = tripType == "personal", onClick = { tripType = "personal" },
                    label = { Text("Personal") }, modifier = Modifier.weight(1f))
                FilterChip(selected = tripType == "business", onClick = { tripType = "business" },
                    label = { Text("Business") }, modifier = Modifier.weight(1f))
            }

            if (tripType == "business") {
                HorizontalDivider()
                Text("Business Details", style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                ExposedDropdownMenuBox(expanded = purposeExpanded, onExpandedChange = { purposeExpanded = it }) {
                    OutlinedTextField(value = purpose, onValueChange = { purpose = it },
                        label = { Text("Purpose of Trip *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = purposeExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(), isError = purpose.isBlank())
                    ExposedDropdownMenu(expanded = purposeExpanded, onDismissRequest = { purposeExpanded = false }) {
                        purposeOptions.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { purpose = option; purposeExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = destination, onValueChange = { destination = it },
                    label = { Text("Destination *") }, placeholder = { Text("e.g. 123 Business Rd, Sydney") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, isError = destination.isBlank())
                OutlinedTextField(value = clientProject, onValueChange = { clientProject = it },
                    label = { Text("Client / Project") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it },
                    label = { Text("Notes") }, modifier = Modifier.fillMaxWidth().height(100.dp), maxLines = 3)
            }

            if (!isValid && (startOdo.isNotEmpty() || endOdo.isNotEmpty() || tripType.isNotEmpty())) {
                Text(when {
                    startInt == null || endInt == null -> "Please enter valid odometer readings."
                    endInt < startInt -> "End reading must be greater than start reading."
                    tripType.isBlank() -> "Please select Personal or Business."
                    purpose.isBlank() -> "Purpose is required for business trips."
                    destination.isBlank() -> "Destination is required for business trips."
                    else -> ""
                }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                viewModel.addManualTrip(date = selectedDateMillis, startOdometer = startInt!!, endOdometer = endInt!!,
                    tripType = tripType, vehicleRego = tripVehicleRego.ifBlank { null },
                    purpose = purpose.ifBlank { null }, destination = destination.ifBlank { null },
                    clientProject = clientProject.ifBlank { null }, notes = notes.ifBlank { null })
                onSaved()
            }, enabled = isValid, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save Trip")
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMillis)
        DatePickerDialog(onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { datePickerState.selectedDateMillis?.let { selectedDateMillis = it }; showDatePicker = false }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }
}
