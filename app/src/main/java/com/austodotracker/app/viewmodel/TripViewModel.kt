package com.austodotracker.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.austodotracker.app.OdoTrackApp
import com.austodotracker.app.data.Trip
import com.austodotracker.app.data.TripRepository
import com.austodotracker.app.data.Vehicle
import com.austodotracker.app.util.NotificationHelper
import com.austodotracker.app.util.SELECTED_VEHICLE_ID_KEY
import com.austodotracker.app.util.XlsxExporter
import com.austodotracker.app.util.dataStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.OutputStream

class TripViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: TripRepository = (application as OdoTrackApp).repository
    private val ctx: Context get() = getApplication()

    val trips: StateFlow<List<Trip>> = repo.allTrips
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val vehicles: StateFlow<List<Vehicle>> = repo.allVehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedVehicle = MutableStateFlow<Vehicle?>(null)
    val selectedVehicle: StateFlow<Vehicle?> = _selectedVehicle.asStateFlow()

    private val _activeTrip = MutableStateFlow<Trip?>(null)
    val activeTrip: StateFlow<Trip?> = _activeTrip.asStateFlow()

    private val _pendingStartOdometer = MutableStateFlow<Int?>(null)
    val pendingStartOdometer: StateFlow<Int?> = _pendingStartOdometer.asStateFlow()

    private val _pendingStartPhoto = MutableStateFlow<File?>(null)
    val pendingStartPhoto: StateFlow<File?> = _pendingStartPhoto.asStateFlow()

    private val _pendingEndOdometer = MutableStateFlow<Int?>(null)
    val pendingEndOdometer: StateFlow<Int?> = _pendingEndOdometer.asStateFlow()

    private val _pendingEndPhoto = MutableStateFlow<File?>(null)
    val pendingEndPhoto: StateFlow<File?> = _pendingEndPhoto.asStateFlow()

    private val _exportResult = MutableStateFlow<ExportResult?>(null)
    val exportResult: StateFlow<ExportResult?> = _exportResult.asStateFlow()

    init {
        viewModelScope.launch { _activeTrip.value = repo.getActiveTrip() }
        viewModelScope.launch {
            ctx.dataStore.data.map { prefs -> prefs[SELECTED_VEHICLE_ID_KEY] }
                .collect { savedId ->
                    if (savedId != null && _selectedVehicle.value == null) {
                        _selectedVehicle.value = repo.getVehicleById(savedId)
                    }
                }
        }
    }

    fun selectVehicle(vehicle: Vehicle) {
        _selectedVehicle.value = vehicle
        viewModelScope.launch {
            ctx.dataStore.edit { prefs -> prefs[SELECTED_VEHICLE_ID_KEY] = vehicle.id }
        }
    }

    fun addVehicle(rego: String, make: String?, model: String?, colour: String?) {
        viewModelScope.launch {
            val id = repo.insertVehicle(
                Vehicle(rego = rego.uppercase().trim(), make = make?.ifBlank { null },
                    model = model?.ifBlank { null }, colour = colour?.ifBlank { null })
            )
            if (_selectedVehicle.value == null) {
                _selectedVehicle.value = repo.getVehicleById(id)
                ctx.dataStore.edit { prefs -> prefs[SELECTED_VEHICLE_ID_KEY] = id }
            }
        }
    }

    fun deleteVehicle(vehicle: Vehicle) {
        viewModelScope.launch {
            repo.deleteVehicle(vehicle)
            if (_selectedVehicle.value?.id == vehicle.id) {
                _selectedVehicle.value = null
                ctx.dataStore.edit { prefs -> prefs.remove(SELECTED_VEHICLE_ID_KEY) }
            }
        }
    }

    fun setPendingStart(odometer: Int, photo: File) {
        _pendingStartOdometer.value = odometer
        _pendingStartPhoto.value = photo
    }

    fun setPendingEnd(odometer: Int, photo: File) {
        _pendingEndOdometer.value = odometer
        _pendingEndPhoto.value = photo
    }

    fun startJourney() {
        val odometer = _pendingStartOdometer.value ?: return
        val photo = _pendingStartPhoto.value
        viewModelScope.launch {
            val id = repo.insert(Trip(
                startOdometer = odometer,
                startPhotoPath = photo?.absolutePath,
                vehicleRego = _selectedVehicle.value?.rego
            ))
            _activeTrip.value = repo.getTripById(id)
            NotificationHelper.showJourneyActiveNotification(ctx)
        }
    }

    fun completeJourneyAsPersonal() {
        val trip = _activeTrip.value ?: return
        val endOdo = _pendingEndOdometer.value ?: return
        val endPhoto = _pendingEndPhoto.value
        viewModelScope.launch {
            repo.update(trip.copy(
                endOdometer = endOdo,
                endPhotoPath = endPhoto?.absolutePath,
                distanceKm = maxOf(0, endOdo - trip.startOdometer),
                tripType = "personal",
                isComplete = true
            ))
            clearActiveTrip()
        }
    }

    fun completeJourneyAsBusiness(purpose: String, destination: String, clientProject: String, notes: String) {
        val trip = _activeTrip.value ?: return
        val endOdo = _pendingEndOdometer.value ?: return
        val endPhoto = _pendingEndPhoto.value
        viewModelScope.launch {
            repo.update(trip.copy(
                endOdometer = endOdo,
                endPhotoPath = endPhoto?.absolutePath,
                distanceKm = maxOf(0, endOdo - trip.startOdometer),
                tripType = "business",
                purpose = purpose.ifBlank { null },
                destination = destination.ifBlank { null },
                clientProject = clientProject.ifBlank { null },
                notes = notes.ifBlank { null },
                isComplete = true
            ))
            clearActiveTrip()
        }
    }

    fun addManualTrip(
        date: Long, startOdometer: Int, endOdometer: Int, tripType: String,
        vehicleRego: String?, purpose: String?, destination: String?,
        clientProject: String?, notes: String?
    ) {
        viewModelScope.launch {
            repo.insert(Trip(
                date = date, startOdometer = startOdometer, endOdometer = endOdometer,
                distanceKm = maxOf(0, endOdometer - startOdometer), tripType = tripType,
                vehicleRego = vehicleRego, purpose = purpose, destination = destination,
                clientProject = clientProject, notes = notes, isComplete = true
            ))
        }
    }

    fun deleteTrip(trip: Trip) { viewModelScope.launch { repo.delete(trip) } }

    fun cancelActiveJourney() {
        val trip = _activeTrip.value ?: return
        viewModelScope.launch { repo.delete(trip); clearActiveTrip() }
    }

    private fun clearActiveTrip() {
        _activeTrip.value = null
        _pendingEndOdometer.value = null
        _pendingEndPhoto.value = null
        NotificationHelper.dismissJourneyNotification(ctx)
    }

    fun exportToXlsx(outputStream: OutputStream, start: Long, end: Long) {
        viewModelScope.launch {
            try {
                val trips = repo.getTripsBetween(start, end)
                XlsxExporter.export(trips, outputStream)
                _exportResult.value = ExportResult.Success(trips.size)
            } catch (e: Exception) {
                _exportResult.value = ExportResult.Error(e.message ?: "Export failed")
            }
        }
    }

    fun clearExportResult() { _exportResult.value = null }
}

sealed class ExportResult {
    data class Success(val count: Int) : ExportResult()
    data class Error(val message: String) : ExportResult()
}
