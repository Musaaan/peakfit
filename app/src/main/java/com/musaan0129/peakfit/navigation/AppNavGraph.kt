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
//import com.musaan0129.peakfit.ui.features.altitude.TestAltitudeScreen
import com.musaan0129.peakfit.ui.features.calories.CaloriesScreen
import com.musaan0129.peakfit.ui.features.equipment.HikingEquipmentScreen
import com.musaan0129.peakfit.ui.features.gohike.AdventureViewModel
import com.musaan0129.peakfit.ui.features.gohike.GoHikeScreen
import com.musaan0129.peakfit.ui.features.gohike.NewAdventureScreen
import com.musaan0129.peakfit.ui.features.listadventure.ListAdventureScreen
import com.musaan0129.peakfit.ui.features.map.MainViewModel
import com.musaan0129.peakfit.ui.features.map.MapScreen
import com.musaan0129.peakfit.ui.features.profile.AppViewModel
import com.musaan0129.peakfit.ui.features.profile.ProfileScreen

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = viewModel()
) {
    // Kita panggil shared AdventureViewModel agar state-nya konsisten
    val adventureViewModel: AdventureViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.GoHike.route,
        modifier = modifier
    ) {
        composable(route = NavRoutes.GoHike.route) {
            GoHikeScreen(
                onNewAdventureClicked = { navController.navigate(NavRoutes.NewAdventure.route) },
                onResumeAdventureClicked = { adventureId ->
                    navController.navigate(NavRoutes.Map.route + "/$adventureId")
                }
            )
        }

        composable(route = NavRoutes.NewAdventure.route) {
            NewAdventureScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() },
                onMountainSelected = { mountainId, mountainName ->
                    // Amankan data passing ke layar equipment
                    navController.navigate(NavRoutes.HikingEquipment.route + "/$mountainId/$mountainName")
                },
            )
        }

        composable(
            route = NavRoutes.HikingEquipment.route + "/{mountainId}/{mountainName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""

            HikingEquipmentScreen(
                mountainId = mountainId,
                mountainName = mountainName,
                onNavigateBack = { navController.popBackStack() },
                viewModel = adventureViewModel,
                onStartAdventure = {
                    navController.navigate(NavRoutes.GoHike.route) {
                        popUpTo(NavRoutes.GoHike.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = NavRoutes.Map.route + "/{adventureId}",
            arguments = listOf(navArgument("adventureId") { type = NavType.StringType })
        ) { backStackEntry ->
            val adventureId = backStackEntry.arguments?.getString("adventureId")
            MapScreen(
                mainViewModel = mainViewModel,
                adventureViewModel = adventureViewModel,
                adventureId = adventureId,
                onFinished = {
                    navController.navigate(NavRoutes.GoHike.route) {
                        popUpTo(NavRoutes.GoHike.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = NavRoutes.ListAdventure.route) { ListAdventureScreen() }
        composable(route = NavRoutes.CaloriesScreen.route) { CaloriesScreen() }
        composable(route = NavRoutes.Profile.route) {
            ProfileScreen(navController = navController, appViewModel = viewModel())
        }
        composable(route = NavRoutes.EditProfile.route) { com.musaan0129.peakfit.ui.features.profile.EditProfileScreen(navController) }
//        composable(route = NavRoutes.TestAltitude.route) { TestAltitudeScreen(onNavigateBack = { navController.popBackStack() }) }
    }
}