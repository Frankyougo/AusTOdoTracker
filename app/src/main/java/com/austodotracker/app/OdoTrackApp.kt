package com.austodotracker.app

import android.app.Application
import com.austodotracker.app.data.TripDatabase
import com.austodotracker.app.data.TripRepository
import com.austodotracker.app.util.BillingManager
import com.austodotracker.app.util.NotificationHelper

class OdoTrackApp : Application() {

    val database by lazy { TripDatabase.getInstance(this) }
    val repository by lazy {
        TripRepository(database.tripDao(), database.vehicleDao())
    }
    val billingManager by lazy { BillingManager(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        billingManager // initialise on startup so purchase state loads immediately
    }
}
