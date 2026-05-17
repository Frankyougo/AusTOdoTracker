package com.austodotracker.app.ui.screens

import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.austodotracker.app.OdoTrackApp
import com.austodotracker.app.viewmodel.ExportResult
import com.austodotracker.app.viewmodel.TripViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(viewModel: TripViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val billingManager = (context.applicationContext as OdoTrackApp).billingManager
    val isExportUnlocked by billingManager.isExportUnlocked.collectAsState()
    val exportResult by viewModel.exportResult.collectAsState()

    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val fyStart = GregorianCalendar(currentYear - 1, Calendar.JULY, 1).timeInMillis
    val fyEnd = GregorianCalendar(currentYear, Calendar.JUNE, 30, 23, 59, 59).timeInMillis
    var selectedStart by remember { mutableLongStateOf(fyStart) }
    var selectedEnd by remember { mutableLongStateOf(fyEnd) }
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { stream ->
                viewModel.exportToXlsx(stream, selectedStart, selectedEnd)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Logbook") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!isExportUnlocked) {
                Spacer(Modifier.weight(1f))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null,
                            modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Unlock Export", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Export your trip logbook as an ATO-compliant Excel spreadsheet — perfect for tax time. One-time purchase, yours forever.",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(4.dp))
                        Button(onClick = { billingManager.launchPurchaseFlow(activity) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.LockOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Unlock Export Feature")
                        }
                        Text("One-time purchase · No subscription",
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.weight(1f))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Export Unlocked", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Export Range", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("Quick select", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = selectedStart == fyStart && selectedEnd == fyEnd,
                                onClick = { selectedStart = fyStart; selectedEnd = fyEnd },
                                label = { Text("FY ${currentYear - 1}–$currentYear") })
                            FilterChip(
                                selected = selectedStart == GregorianCalendar(currentYear - 2, Calendar.JULY, 1).timeInMillis,
                                onClick = {
                                    selectedStart = GregorianCalendar(currentYear - 2, Calendar.JULY, 1).timeInMillis
                                    selectedEnd = GregorianCalendar(currentYear - 1, Calendar.JUNE, 30, 23, 59, 59).timeInMillis
                                },
                                label = { Text("FY ${currentYear - 2}–${currentYear - 1}") })
                        }
                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("From", style = MaterialTheme.typography.labelSmall)
                                Text(dateFormat.format(Date(selectedStart)), style = MaterialTheme.typography.bodyMedium)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("To", style = MaterialTheme.typography.labelSmall)
                                Text(dateFormat.format(Date(selectedEnd)), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ATO Logbook Export", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("The exported spreadsheet includes all columns required by the Australian Tax Office: date, odometer readings, distance, purpose, destination, and client/project.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = {
                    val filename = "vehicle_log_${SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())}.xlsx"
                    createDocumentLauncher.launch(filename)
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Export to Excel (.xlsx)")
                }
                exportResult?.let { result ->
                    when (result) {
                        is ExportResult.Success -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                            Text("Exported ${result.count} trips successfully.", modifier = Modifier.padding(16.dp))
                        }
                        is ExportResult.Error -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
                            Text("Export failed: ${result.message}", modifier = Modifier.padding(16.dp))
                        }
                    }
                    LaunchedEffect(result) { kotlinx.coroutines.delay(4000); viewModel.clearExportResult() }
                }
            }
        }
    }
}
