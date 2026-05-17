package com.austodotracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.austodotracker.app.data.Vehicle
import com.austodotracker.app.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleScreen(viewModel: TripViewModel, onBack: () -> Unit) {
    val vehicles by viewModel.vehicles.collectAsState()
    val selectedVehicle by viewModel.selectedVehicle.collectAsState()
    var vehicleToDelete by remember { mutableStateOf<Vehicle?>(null) }
    var rego by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var colour by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Vehicles") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                actions = { IconButton(onClick = { showForm = !showForm }) { Icon(Icons.Default.Add, contentDescription = "Add Vehicle") } })
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (showForm) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Add New Vehicle", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = rego, onValueChange = { rego = it.uppercase() },
                                label = { Text("Registration Plate *") }, placeholder = { Text("e.g. ABC123") },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                modifier = Modifier.fillMaxWidth(), singleLine = true, isError = rego.isBlank())
                            OutlinedTextField(value = make, onValueChange = { make = it }, label = { Text("Make") },
                                placeholder = { Text("e.g. Toyota") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") },
                                placeholder = { Text("e.g. HiLux") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            OutlinedTextField(value = colour, onValueChange = { colour = it }, label = { Text("Colour") },
                                placeholder = { Text("e.g. White") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { rego = ""; make = ""; model = ""; colour = ""; showForm = false },
                                    modifier = Modifier.weight(1f)) { Text("Cancel") }
                                Button(onClick = { viewModel.addVehicle(rego, make, model, colour); rego = ""; make = ""; model = ""; colour = ""; showForm = false },
                                    enabled = rego.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Save") }
                            }
                        }
                    }
                }
            }
            if (vehicles.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null,
                                modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("No vehicles added yet.", style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Tap + to add your first vehicle.", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(vehicles, key = { it.id }) { vehicle ->
                    val isSelected = vehicle.id == selectedVehicle?.id
                    Card(modifier = Modifier.fillMaxWidth(), onClick = { viewModel.selectVehicle(vehicle) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                        border = if (isSelected) CardDefaults.outlinedCardBorder() else null) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(vehicle.rego, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (isSelected) { Badge { Text(text = "Active") } }
                                }
                                val details = listOfNotNull(vehicle.make, vehicle.model, vehicle.colour).joinToString(" · ")
                                if (details.isNotBlank()) {
                                    Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { vehicleToDelete = vehicle }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    vehicleToDelete?.let { vehicle ->
        AlertDialog(onDismissRequest = { vehicleToDelete = null },
            title = { Text("Delete ${vehicle.rego}?") },
            text = { Text("This vehicle will be removed. Past trips will not be affected.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteVehicle(vehicle); vehicleToDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { vehicleToDelete = null }) { Text("Cancel") } })
    }
}
