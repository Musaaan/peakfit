package com.musaan0129.peakfit.navigation

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.musaan0129.peakfit.ui.features.sensor.TestAltitudeScreen
import com.musaan0129.peakfit.ui.features.achievement.CaloriesScreen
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
            val adventureViewModel: AdventureViewModel = viewModel()
            val context = LocalContext.current

            GoHikeScreen(
                viewModel = adventureViewModel,
                onNewAdventureClicked = {
                    navController.navigate(NavRoutes.NewAdventure.route)
                },
                onPlannedAdventureClicked = { plannedAdventure ->
                    val selectedMountain = mainViewModel.mountains.value.find { it.id == plannedAdventure.mountainId }

                    if (selectedMountain != null) {
                        mainViewModel.selectAndLoadMountain(selectedMountain)

                        // 🔴 PERBAIKAN DISINI: Sisipkan parameter adventureId ke dalam rute
                        navController.navigate(
                            NavRoutes.HikingEquipment.route +
                                    "/${plannedAdventure.mountainId}" +
                                    "/${plannedAdventure.mountainName}" +
                                    "/false" +
                                    "?adventureId=${plannedAdventure.id}" // <--- TAMBAHKAN BARIS INI
                        )
                    } else {
                        Toast.makeText(context, "Mohon tunggu, data gunung sedang dimuat...", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        composable(route = NavRoutes.NewAdventure.route) {
            NewAdventureScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() },
                onMountainSelected = { mountainId, mountainName ->
                    // Arahkan ke PlanHikeScreen terlebih dahulu untuk memilih rencana vs langsung
                    navController.navigate("plan_hike/$mountainId/$mountainName")
                },
            )
        }

        composable(
            route = "plan_hike/{mountainId}/{mountainName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            LocalContext.current
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""

            val weatherViewModel: com.musaan0129.peakfit.ui.features.weather.WeatherViewModel = viewModel()
            val weatherState by weatherViewModel.weatherState.collectAsState()

            val mountains by mainViewModel.mountains.collectAsState()
            val selectedMountain = mountains.find { it.id == mountainId }

            LaunchedEffect(selectedMountain) {
                if (selectedMountain != null && weatherState is com.musaan0129.peakfit.ui.features.weather.WeatherUiState.Idle) {
                    weatherViewModel.fetchWeatherForLocation(selectedMountain.startLat, selectedMountain.startLon)
                }
            }

            com.musaan0129.peakfit.ui.features.gohike.PlanHikeScreen(
                mountainName = mountainName,
                weatherState = weatherState,
                onConfirmHike = { selectedDateMillis ->
                    if (selectedDateMillis == null) {
                        // LANGSUNG MENDAKI (isPlanningMode = false)
                        navController.navigate(
                            NavRoutes.HikingEquipment.route + "/$mountainId/$mountainName/false"
                        )
                    } else {
                        // RENCANA PENDAKIAN (isPlanningMode = true)
                        // Simpan tanggal ke argument untuk digunakan saat menyimpan nanti
                        navController.navigate(
                            NavRoutes.HikingEquipment.route + "/$mountainId/$mountainName/true?date=$selectedDateMillis"
                        )
                    }
                }
            )
        }

        composable(
            route = NavRoutes.HikingEquipment.route + "/{mountainId}/{mountainName}/{isPlanningMode}?adventureId={adventureId}&date={date}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType },
                navArgument("isPlanningMode") { type = NavType.BoolType },
                navArgument("adventureId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("date") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""
            val isPlanningMode = backStackEntry.arguments?.getBoolean("isPlanningMode") ?: false
            val adventureId = backStackEntry.arguments?.getString("adventureId")
            val dateMillis = backStackEntry.arguments?.getLong("date") ?: 0L

            val adventureViewModel: AdventureViewModel = viewModel()

            HikingEquipmentScreen(
                mountainName = mountainName,
                adventureId = adventureId,
                isPlanningMode = isPlanningMode,
                onNavigateBack = { navController.popBackStack() },
                onSavePlan = {
                    adventureViewModel.savePlannedAdventure(
                        adventureId = adventureId,
                        mountainId = mountainId,
                        mountainName = mountainName,
                        plannedDateMillis = dateMillis,
                        onComplete = {
                            navController.popBackStack(NavRoutes.GoHike.route, inclusive = false)
                        }
                    )
                },
                onStartHike = {
                    val selectedMountain = mainViewModel.mountains.value.find { it.id == mountainId }
                    if (selectedMountain != null) {
                        mainViewModel.selectAndLoadMountain(selectedMountain)
                    }
                    navController.navigate(NavRoutes.Map.route + "/${adventureId ?: "new"}") {
                        popUpTo(NavRoutes.GoHike.route) { inclusive = false }
                    }
                }
            )
        }

        composable(
            route = NavRoutes.Map.route + "/{adventureId}",
            arguments = listOf(navArgument("adventureId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val rawAdventureId = backStackEntry.arguments?.getString("adventureId")
            val adventureId = if (rawAdventureId == "new") null else rawAdventureId

            MapScreen(
                viewModel = mainViewModel,
                adventureId = adventureId,
                onFinished = {
                    navController.popBackStack(NavRoutes.GoHike.route, inclusive = false)
                    navController.navigate(NavRoutes.ListAdventure.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(route = NavRoutes.ListAdventure.route) {
            ListAdventureScreen()
        }

        composable(route = NavRoutes.CaloriesScreen.route) {
            val appViewModel: AppViewModel = viewModel()
            val adventureViewModel: AdventureViewModel = viewModel()

            CaloriesScreen(
                appViewModel = appViewModel,
                adventureViewModel = adventureViewModel
            )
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