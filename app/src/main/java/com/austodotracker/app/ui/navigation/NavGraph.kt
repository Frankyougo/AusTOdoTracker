package com.austodotracker.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.austodotracker.app.ui.screens.*
import com.austodotracker.app.viewmodel.TripViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: TripViewModel,
    startDestination: String = "home"
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onStartJourney = { navController.navigate("camera/start") },
                onEndJourney = { navController.navigate("camera/end") },
                onViewTrips = { navController.navigate("trip_list") },
                onExport = { navController.navigate("export") },
                onManualEntry = { navController.navigate("manual_entry") },
                onManageVehicles = { navController.navigate("vehicles") }
            )
        }

        composable("vehicles") {
            VehicleScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable("manual_entry") {
            ManualEntryScreen(
                viewModel = viewModel,
                onSaved = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "camera/{mode}",
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "start"
            CameraScreen(
                mode = mode, viewModel = viewModel,
                onPhotoCaptured = { navController.navigate("confirm/$mode") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "confirm/{mode}",
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "start"
            OdometerConfirmScreen(
                mode = mode, viewModel = viewModel,
                onConfirmed = {
                    if (mode == "start") {
                        viewModel.startJourney()
                        navController.navigate("home") { popUpTo("home") { inclusive = true } }
                    } else {
                        navController.navigate("trip_type")
                    }
                },
                onRetake = {
                    navController.navigate("camera/$mode") { popUpTo("confirm/$mode") { inclusive = true } }
                }
            )
        }

        composable("trip_type") {
            TripTypeScreen(
                viewModel = viewModel,
                onPersonal = {
                    viewModel.completeJourneyAsPersonal()
                    navController.navigate("home") { popUpTo("home") { inclusive = true } }
                },
                onBusiness = { navController.navigate("business_details") }
            )
        }

        composable("business_details") {
            BusinessDetailsScreen(
                viewModel = viewModel,
                onSave = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                onBack = { navController.popBackStack() }
            )
        }

        composable("trip_list") {
            TripListScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable("export") {
            ExportScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
    }
}
