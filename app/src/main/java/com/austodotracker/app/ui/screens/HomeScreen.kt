package com.austodotracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.austodotracker.app.data.Vehicle
import com.austodotracker.app.data.displayName
import com.austodotracker.app.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: TripViewModel,
    onStartJourney: () -> Unit,
    onEndJourney: () -> Unit,
    onViewTrips: () -> Unit,
    onExport: () -> Unit,
    onManualEntry: () -> Unit,
    onManageVehicles: () -> Unit
) {
    val activeTrip by viewModel.activeTrip.collectAsState()
    val trips by viewModel.trips.collectAsState()
    val vehicles by viewModel.vehicles.collectAsState()
    val selectedVehicle by viewModel.selectedVehicle.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }
    var vehicleMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AusTOdoTracker", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    IconButton(onClick = onViewTrips) {
                        Icon(Icons.Default.List, contentDescription = "Trip History",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = onExport) {
                        Icon(Icons.Default.Share, contentDescription = "Export",
                            tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DirectionsCar, contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active Vehicle", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text(
                            selectedVehicle?.displayName() ?: "No vehicle selected",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Box {
                        TextButton(onClick = { vehicleMenuExpanded = true }) {
                            Text(if (vehicles.isEmpty()) "Add" else "Switch")
                        }
                        DropdownMenu(expanded = vehicleMenuExpanded, onDismissRequest = { vehicleMenuExpanded = false }) {
                            vehicles.forEach { vehicle ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(vehicle.displayName())
                                            if (vehicle.id == selectedVehicle?.id) {
                                                Spacer(Modifier.width(8.dp))
                                                Badge { Text(text = "✓") }
                                            }
                                        }
                                    },
                                    onClick = { viewModel.selectVehicle(vehicle); vehicleMenuExpanded = false }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Manage Vehicles") },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                onClick = { vehicleMenuExpanded = false; onManageVehicles() }
                            )
                        }
                    }
                }
            }

            if (activeTrip != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(8.dp))
                            Text("Journey in Progress", style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                        Text("Started at ${activeTrip!!.startOdometer} km" + (activeTrip!!.vehicleRego?.let { " · $it" } ?: ""),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        Spacer(Modifier.height(4.dp))
                        Button(onClick = onEndJourney, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Flag, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("End Journey & Log Odometer")
                        }
                        OutlinedButton(onClick = { showCancelDialog = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Cancel Journey", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            } else {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.AddCircle, contentDescription = null,
                            modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Ready to start a new journey?", style = MaterialTheme.typography.titleMedium)
                        Text("Take a photo of your odometer to begin logging.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = onStartJourney, modifier = Modifier.fillMaxWidth(), enabled = selectedVehicle != null) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Start Journey")
                        }
                        if (selectedVehicle == null) {
                            Text("Add a vehicle above before starting a journey.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        OutlinedButton(onClick = onManualEntry, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Outlined.EditNote, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Enter Trip Manually")
                        }
                    }
                }
            }

            val completedTrips = trips.filter { it.isComplete }
            val businessKm = completedTrips.filter { it.tripType == "business" }.sumOf { it.distanceKm ?: 0 }
            val totalKm = completedTrips.sumOf { it.distanceKm ?: 0 }

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("This Year", style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        StatItem("Total Trips", completedTrips.size.toString())
                        StatItem("Business km", "$businessKm km")
                        StatItem("Total km", "$totalKm km")
                    }
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Journey?") },
            text = { Text("This will delete the in-progress journey. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelActiveJourney(); showCancelDialog = false }) {
                    Text("Cancel Journey", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showCancelDialog = false }) { Text("Keep") } }
        )
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
