package com.austodotracker.app.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.austodotracker.app.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OdometerConfirmScreen(mode: String, viewModel: TripViewModel, onConfirmed: () -> Unit, onRetake: () -> Unit) {
    val pendingStart by viewModel.pendingStartOdometer.collectAsState()
    val pendingEnd by viewModel.pendingEndOdometer.collectAsState()
    val startPhoto by viewModel.pendingStartPhoto.collectAsState()
    val endPhoto by viewModel.pendingEndPhoto.collectAsState()
    val activeTrip by viewModel.activeTrip.collectAsState()

    val currentReading = if (mode == "start") pendingStart else pendingEnd
    val currentPhoto = if (mode == "start") startPhoto else endPhoto
    var odometerText by remember(currentReading) { mutableStateOf(currentReading?.toString() ?: "") }

    val title = if (mode == "start") "Confirm Start Reading" else "Confirm End Reading"
    val distanceText = if (mode == "end") {
        val start = activeTrip?.startOdometer
        val end = odometerText.toIntOrNull()
        if (start != null && end != null && end > start) "${end - start} km" else null
    } else null

    Scaffold(topBar = { TopAppBar(title = { Text(title) }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            currentPhoto?.let { file ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(model = Uri.fromFile(file), contentDescription = "Odometer photo",
                        modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Crop)
                }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Odometer Reading (km)", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Check the reading below — edit if the camera misread any digits.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = odometerText, onValueChange = { new ->
                        if (new.all { it.isDigit() } && new.length <= 8) {
                            odometerText = new
                            val parsed = new.toIntOrNull()
                            if (mode == "start" && parsed != null) viewModel.setPendingStart(parsed, currentPhoto!!)
                            else if (mode == "end" && parsed != null) viewModel.setPendingEnd(parsed, currentPhoto!!)
                        }
                    }, label = { Text("Odometer (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(), singleLine = true, isError = odometerText.isEmpty())
                    if (odometerText.isEmpty()) {
                        Text("Could not auto-read the odometer — please type the value",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            distanceText?.let {
                Card(modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Distance this trip", style = MaterialTheme.typography.labelMedium)
                            Text(it, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        }
                        activeTrip?.startOdometer?.let { start ->
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Start", style = MaterialTheme.typography.labelSmall)
                                Text("$start km", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onRetake, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Refresh, contentDescription = null); Spacer(Modifier.width(4.dp)); Text("Retake")
                }
                Button(onClick = onConfirmed, enabled = odometerText.isNotEmpty() && odometerText.toIntOrNull() != null,
                    modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Check, contentDescription = null); Spacer(Modifier.width(4.dp))
                    Text(if (mode == "start") "Start Journey" else "Next")
                }
            }
        }
    }
}
