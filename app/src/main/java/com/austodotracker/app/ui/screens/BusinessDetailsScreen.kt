package com.austodotracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.austodotracker.app.viewmodel.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDetailsScreen(viewModel: TripViewModel, onSave: () -> Unit, onBack: () -> Unit) {
    var purpose by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var clientProject by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val purposeOptions = listOf("Networking Meeting", "Client Meeting", "Site Visit", "Video Production (Shoot)", "Other")
    var purposeExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Business Trip Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("These details are required for your ATO vehicle logbook.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            ExposedDropdownMenuBox(expanded = purposeExpanded, onExpandedChange = { purposeExpanded = it }) {
                OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Purpose of Trip *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = purposeExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(), isError = purpose.isBlank())
                ExposedDropdownMenu(expanded = purposeExpanded, onDismissRequest = { purposeExpanded = false }) {
                    purposeOptions.forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = { purpose = option; purposeExpanded = false })
                    }
                }
            }
            OutlinedTextField(value = destination, onValueChange = { destination = it }, label = { Text("Destination *") },
                placeholder = { Text("e.g. 123 Business Rd, Sydney") }, modifier = Modifier.fillMaxWidth(), singleLine = true, isError = destination.isBlank())
            OutlinedTextField(value = clientProject, onValueChange = { clientProject = it }, label = { Text("Client / Project") },
                placeholder = { Text("e.g. Acme Corp – Q2 audit") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") },
                placeholder = { Text("Any additional details…") }, modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 4)
            val isValid = purpose.isNotBlank() && destination.isNotBlank()
            if (!isValid) {
                Text("Purpose and Destination are required for ATO logbook compliance.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                viewModel.completeJourneyAsBusiness(purpose = purpose, destination = destination, clientProject = clientProject, notes = notes)
                onSave()
            }, enabled = isValid, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Save Business Trip")
            }
        }
    }
}
