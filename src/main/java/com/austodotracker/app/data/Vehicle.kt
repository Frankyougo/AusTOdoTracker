package com.austodotracker.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rego: String,
    val make: String? = null,
    val model: String? = null,
    val colour: String? = null
)

fun Vehicle.displayName(): String {
    val details = listOfNotNull(make, model).joinToString(" ")
    return if (details.isNotBlank()) "$rego - $details" else rego
}
