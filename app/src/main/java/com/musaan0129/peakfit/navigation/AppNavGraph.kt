package com.musaan0129.peakfit.navigation

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.musaan0129.peakfit.ui.features.altitude.TestAltitudeScreen
import com.musaan0129.peakfit.ui.features.calories.CaloriesScreen
import com.musaan0129.peakfit.ui.features.equipment.HikingEquipmentScreen
import com.musaan0129.peakfit.ui.features.gohike.AdventureViewModel
import com.musaan0129.peakfit.ui.features.gohike.GoHikeScreen
import com.musaan0129.peakfit.ui.features.gohike.NewAdventureScreen
import com.musaan0129.peakfit.ui.features.listadventure.ListAdventureScreen
import com.musaan0129.peakfit.ui.features.map.MainViewModel
import com.musaan0129.peakfit.ui.features.map.MapScreen
import com.musaan0129.peakfit.ui.features.profile.AppViewModel
import com.musaan0129.peakfit.ui.features.profile.EditProfileScreen
import com.musaan0129.peakfit.ui.features.profile.ProfileScreen

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.GoHike.route,
        modifier = modifier
    ) {
        composable(route = NavRoutes.GoHike.route) {
            GoHikeScreen(
                onNewAdventureClicked = {
                    navController.navigate(NavRoutes.NewAdventure.route)
                }
            )
        }

        composable(route = NavRoutes.NewAdventure.route) {
            NewAdventureScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() },
                onMountainSelected = { mountainId, mountainName ->
                    navController.navigate(NavRoutes.HikingEquipment.route + "/$mountainId/$mountainName")
                },
            )
        }

        composable(route = NavRoutes.Map.route) {
            val adventureViewModel: AdventureViewModel = viewModel()

            MapScreen(
                viewModel = mainViewModel,
                onFinished = {
                    navController.navigate(NavRoutes.ListAdventure.route) {
                        popUpTo(NavRoutes.GoHike.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = NavRoutes.HikingEquipment.route + "/{mountainId}/{mountainName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val context = LocalContext.current
            backStackEntry.arguments?.getString("mountainId")
            val mountainName = backStackEntry.arguments?.getString("mountainName")

            HikingEquipmentScreen(
                mountainName = mountainName,
                onNavigateBack = { navController.popBackStack() },
                onStartAdventure = {
                    Toast.makeText(context, "Persiapan Selesai! Selamat Mendaki.", Toast.LENGTH_SHORT).show()
                    navController.navigate(NavRoutes.Map.route) {
                        popUpTo(NavRoutes.GoHike.route) { inclusive = false }
                    }
                }
            )
        }

        composable(route = NavRoutes.ListAdventure.route) {
            ListAdventureScreen()
        }

        composable(route = NavRoutes.CaloriesScreen.route) {
            CaloriesScreen()
        }

        composable(route = NavRoutes.Profile.route) {
            val appViewModel: AppViewModel = viewModel()
            ProfileScreen(
                navController = navController,
                appViewModel = appViewModel
            )
        }

        composable(route = NavRoutes.EditProfile.route) {
            EditProfileScreen(navController)
        }

        composable(route = NavRoutes.TestAltitude.route) {
            TestAltitudeScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}