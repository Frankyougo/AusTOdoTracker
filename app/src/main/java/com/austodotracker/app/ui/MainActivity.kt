package com.austodotracker.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.austodotracker.app.ui.navigation.NavGraph
import com.austodotracker.app.ui.theme.OdoTrackTheme
import com.austodotracker.app.viewmodel.TripViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TripViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OdoTrackTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    val endJourney = intent?.getBooleanExtra("end_journey", false) ?: false
                    NavGraph(
                        navController = navController,
                        viewModel = viewModel,
                        startDestination = if (endJourney) "camera/end" else "home"
                    )
                }
            }
        }
    }
}
