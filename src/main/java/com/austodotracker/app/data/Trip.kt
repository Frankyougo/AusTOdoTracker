package com.austodotracker.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val vehicleRego: String? = null,
    val startOdometer: Int,
    val endOdometer: Int? = null,
    val distanceKm: Int? = null,
    val tripType: String? = null,
    val purpose: String? = null,
    val destination: String? = null,
    val clientProject: String? = null,
    val notes: String? = null,
    val startPhotoPath: String? = null,
    val endPhotoPath: String? = null,
    val isComplete: Boolean = false
)
