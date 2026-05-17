package com.austodotracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.austodotracker.app.data.Trip
import com.austodotracker.app.viewmodel.TripViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripListScreen(viewModel: TripViewModel, onBack: () -> Unit) {
    val trips by viewModel.trips.collectAsState()
    val completed = trips.filter { it.isComplete }.sortedByDescending { it.date }
    var tripToDelete by remember { mutableStateOf<Trip?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Trip History") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } })
        }
    ) { padding ->
        if (completed.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No trips recorded yet.", style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(completed, key = { it.id }) { trip ->
                    TripCard(trip = trip, onDelete = { tripToDelete = trip })
                }
            }
        }
    }

    tripToDelete?.let { trip ->
        AlertDialog(onDismissRequest = { tripToDelete = null },
            title = { Text("Delete trip?") },
            text = { Text("This trip will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteTrip(trip); tripToDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { tripToDelete = null }) { Text("Cancel") } })
    }
}

@Composable
private fun TripCard(trip: Trip, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())
    val isBusiness = trip.tripType == "business"
    Card(modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isBusiness) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(if (isBusiness) Icons.Default.Business else Icons.Default.Home, contentDescription = null,
                tint = if (isBusiness) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(dateFormat.format(Date(trip.date)), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${trip.distanceKm ?: 0} km", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${trip.startOdometer} → ${trip.endOdometer ?: "?"} km",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    trip.vehicleRego?.let {
                        Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                            Text(text = it, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                }
                if (isBusiness) {
                    Spacer(Modifier.height(4.dp))
                    trip.purpose?.let { Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium) }
                    trip.destination?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    trip.clientProject?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                }
                trip.notes?.let {
                    Spacer(Modifier.height(2.dp))
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
