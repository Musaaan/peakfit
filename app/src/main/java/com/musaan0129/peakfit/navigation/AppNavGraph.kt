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
import com.musaan0129.peakfit.ui.features.achievement.CaloriesScreen
import com.musaan0129.peakfit.ui.features.equipment.HikingEquipmentScreen
import com.musaan0129.peakfit.ui.features.gohike.AdventureViewModel
import com.musaan0129.peakfit.ui.features.gohike.GoHikeScreen
import com.musaan0129.peakfit.ui.features.gohike.NewAdventureScreen
import com.musaan0129.peakfit.ui.features.listadventure.ListAdventureScreen
import com.musaan0129.peakfit.ui.features.map.MainViewModel
import com.musaan0129.peakfit.ui.features.map.MapScreen
import com.musaan0129.peakfit.ui.features.map.RouteSelectionScreen
import com.musaan0129.peakfit.ui.features.profile.AppViewModel
import com.musaan0129.peakfit.ui.features.profile.EditProfileScreen
import com.musaan0129.peakfit.ui.features.profile.ProfileScreen
import com.musaan0129.peakfit.ui.features.sensor.TestAltitudeScreen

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
                        mainViewModel.selectAndLoadMountain(
                            mountain = selectedMountain,
                            selectedGeoJsonFile = plannedAdventure.geojsonFileName // 🔴 Diubah dari geojsonFileName ke selectedGeoJsonFile
                        )

                        val routeNameParam = plannedAdventure.routeName.ifEmpty { "Rute" }

                        navController.navigate(
                            NavRoutes.HikingEquipment.route +
                                    "/${plannedAdventure.mountainId}" +
                                    "/${plannedAdventure.mountainName}" +
                                    "/${plannedAdventure.routeId}" +
                                    "/$routeNameParam" + // 🔴 Ditambahkan routeName
                                    "/${plannedAdventure.geojsonFileName}" +
                                    "/false" +
                                    "?adventureId=${plannedAdventure.id}"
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
                    navController.navigate("${NavRoutes.RouteSelection.route}/$mountainId/$mountainName")
                },
            )
        }

        composable(
            route = "${NavRoutes.RouteSelection.route}/{mountainId}/{mountainName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""

            RouteSelectionScreen(
                mountainId = mountainId,
                mountainName = mountainName,
                mainViewModel = mainViewModel,
                onRouteSelected = { route ->
                    navController.navigate(
                        "plan_hike/$mountainId/$mountainName/${route.id}/${route.name}/${route.geojsonFileName}"
                    )
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "plan_hike/{mountainId}/{mountainName}/{routeId}/{routeName}/{geojsonFileName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType },
                navArgument("routeId") { type = NavType.StringType },
                navArgument("routeName") { type = NavType.StringType },
                navArgument("geojsonFileName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""
            val routeId = backStackEntry.arguments?.getString("routeId") ?: ""
            val routeName = backStackEntry.arguments?.getString("routeName") ?: ""
            val geojsonFileName = backStackEntry.arguments?.getString("geojsonFileName") ?: ""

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
                mountainName = "$mountainName ($routeName)",
                weatherState = weatherState,
                onConfirmHike = { selectedDateMillis ->
                    val isPlanningMode = selectedDateMillis != null
                    val queryDate = if (isPlanningMode) "?date=$selectedDateMillis" else ""

                    navController.navigate(
                        NavRoutes.HikingEquipment.route +
                                "/$mountainId/$mountainName/$routeId/$routeName/$geojsonFileName/$isPlanningMode$queryDate"
                    )
                }
            )
        }

        // 🔴 UPDATE: Menambahkan {routeName} ke dalam pola Rute Navigasi
        composable(
            route = NavRoutes.HikingEquipment.route + "/{mountainId}/{mountainName}/{routeId}/{routeName}/{geojsonFileName}/{isPlanningMode}?adventureId={adventureId}&date={date}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType },
                navArgument("routeId") { type = NavType.StringType },
                navArgument("routeName") { type = NavType.StringType }, // 🔴 Tambah argument routeName
                navArgument("geojsonFileName") { type = NavType.StringType },
                navArgument("isPlanningMode") { type = NavType.BoolType },
                navArgument("adventureId") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("date") { type = NavType.LongType; defaultValue = 0L }
            )
        ) { backStackEntry ->
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""
            val routeId = backStackEntry.arguments?.getString("routeId") ?: ""
            val routeName = backStackEntry.arguments?.getString("routeName") ?: "" // 🔴 Ambil nilai routeName
            val geojsonFileName = backStackEntry.arguments?.getString("geojsonFileName") ?: ""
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
                        routeId = routeId,
                        routeName = routeName, // 🔴 Parameter routeName sekarang berhasil dikirim
                        geojsonFileName = geojsonFileName,
                        plannedDateMillis = dateMillis,
                        onComplete = {
                            navController.popBackStack(NavRoutes.GoHike.route, inclusive = false)
                        }
                    )
                },
                onStartHike = {
                    val selectedMountain = mainViewModel.mountains.value.find { it.id == mountainId }
                    if (selectedMountain != null) {
                        mainViewModel.selectAndLoadMountain(
                            mountain = selectedMountain,
                            selectedGeoJsonFile = geojsonFileName // 🔴 Sesuaikan nama parameter ViewModel
                        )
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