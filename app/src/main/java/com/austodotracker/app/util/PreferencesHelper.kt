package com.austodotracker.app.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "austodotracker_prefs")

val SELECTED_VEHICLE_ID_KEY = longPreferencesKey("selected_vehicle_id")
