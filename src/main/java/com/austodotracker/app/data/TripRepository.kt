package com.austodotracker.app.data

import kotlinx.coroutines.flow.Flow

class TripRepository(
    private val dao: TripDao,
    private val vehicleDao: VehicleDao
) {
    val allTrips: Flow<List<Trip>> = dao.getAllTrips()
    val completedTrips: Flow<List<Trip>> = dao.getCompletedTrips()
    val allVehicles: Flow<List<Vehicle>> = vehicleDao.getAllVehicles()

    suspend fun insert(trip: Trip): Long = dao.insert(trip)
    suspend fun update(trip: Trip) = dao.update(trip)
    suspend fun delete(trip: Trip) = dao.delete(trip)
    suspend fun deleteById(id: Long) = dao.deleteById(id)
    suspend fun getActiveTrip(): Trip? = dao.getActiveTrip()
    suspend fun getTripById(id: Long): Trip? = dao.getTripById(id)
    suspend fun getTripsBetween(start: Long, end: Long): List<Trip> =
        dao.getTripsBetween(start, end)

    suspend fun insertVehicle(vehicle: Vehicle): Long = vehicleDao.insert(vehicle)
    suspend fun deleteVehicle(vehicle: Vehicle) = vehicleDao.delete(vehicle)
    suspend fun getVehicleById(id: Long): Vehicle? = vehicleDao.getById(id)
}
