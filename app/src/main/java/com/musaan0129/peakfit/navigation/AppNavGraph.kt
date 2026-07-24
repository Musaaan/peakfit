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
//import com.musaan0129.peakfit.ui.features.profile.EditProfileScreen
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
            val context = LocalContext.current // Tambahkan context untuk Toast

            GoHikeScreen(
                viewModel = adventureViewModel,
                onNewAdventureClicked = {
                    navController.navigate(NavRoutes.NewAdventure.route)
                },
                onPlannedAdventureClicked = { plannedAdventure ->
                    // 1. CARI DATA GUNUNG DARI VIEWMODEL
                    val selectedMountain = mainViewModel.mountains.value.find { it.id == plannedAdventure.mountainId }

                    if (selectedMountain != null) {
                        // 2. SURUH MAINVIEWMODEL MENYIAPKAN PETA SEBELUM PINDAH
                        mainViewModel.selectAndLoadMountain(selectedMountain)

                        // 3. NAVIGASI KE MAP
                        navController.navigate(NavRoutes.Map.route + "/${plannedAdventure.id}")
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
                    // Pastikan mainViewModel.selectAndLoadMountain(mountain) juga dipanggil di NewAdventureScreen
                    // saat gunung dipilih jika belum ada.
                    navController.navigate(NavRoutes.HikingEquipment.route + "/$mountainId/$mountainName")
                },
            )
        }

// Di dalam AppNavGraph.kt
        composable(
            route = NavRoutes.Map.route + "/{adventureId}",
            arguments = listOf(navArgument("adventureId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val rawAdventureId = backStackEntry.arguments?.getString("adventureId")
            val adventureId = if (rawAdventureId == "new") null else rawAdventureId
            val adventureViewModel: AdventureViewModel = viewModel()

            MapScreen(
                viewModel = mainViewModel,
                adventureId = adventureId,
                onFinished = {
                    // ✨ SOLUSI GPU CRASH & TOMBOL MACET

                    // 1. Hancurkan layar Peta secara bersih (Simulasi tekan tombol Back ke Beranda)
                    navController.popBackStack(NavRoutes.GoHike.route, inclusive = false)

                    // 2. Pindah ke Riwayat menggunakan standar Bottom Bar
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


// ... (Kode sebelumnya tetap sama sampai blok composable NewAdventure) ...

        composable(
            route = NavRoutes.HikingEquipment.route + "/{mountainId}/{mountainName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val mountainId = backStackEntry.arguments?.getString("mountainId")
            val mountainName = backStackEntry.arguments?.getString("mountainName")

            HikingEquipmentScreen(
                mountainId = mountainId,
                mountainName = mountainName,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPlanHike = { mId, mName ->
                    // Arahkan ke layar cuaca & jadwal
                    navController.navigate("plan_hike/$mId/$mName")
                }
            )
        }
        composable(
            route = "plan_hike/{mountainId}/{mountainName}",
            arguments = listOf(
                navArgument("mountainId") { type = NavType.StringType },
                navArgument("mountainName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val context = LocalContext.current
            val mountainId = backStackEntry.arguments?.getString("mountainId") ?: ""
            val mountainName = backStackEntry.arguments?.getString("mountainName") ?: ""

            val adventureViewModel: AdventureViewModel = viewModel()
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
                        Toast.makeText(context, "Membuka Peta...", Toast.LENGTH_SHORT).show()
                        if (selectedMountain != null) {
                            mainViewModel.selectAndLoadMountain(selectedMountain)
                        }
                        navController.navigate(NavRoutes.Map.route + "/new") {
                            popUpTo(NavRoutes.GoHike.route) { inclusive = false }
                        }
                    } else {
                        adventureViewModel.savePlannedAdventure(
                            mountainId = mountainId,
                            mountainName = mountainName,
                            plannedDateMillis = selectedDateMillis,
                            onComplete = {}
                        )
                        Toast.makeText(context, "Rencana pendakian tersimpan!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack(NavRoutes.GoHike.route, inclusive = false)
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