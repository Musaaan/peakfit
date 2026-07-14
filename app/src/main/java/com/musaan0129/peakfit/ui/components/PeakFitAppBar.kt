package com.musaan0129.peakfit.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow // <--- IMPORT PENTING INI
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.musaan0129.peakfit.R
import com.musaan0129.peakfit.navigation.AppNavGraph
import com.musaan0129.peakfit.navigation.NavRoutes
import com.musaan0129.peakfit.ui.theme.PeakFitTheme

@RequiresApi(Build.VERSION_CODES.Q)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeakFitAppBar() {
    val navController = rememberNavController()

    val navItemList = listOf(
        NavItem(
            deskripsi = "Riwayat",
            icon = painterResource(R.drawable.baseline_format_list_bulleted_24),
            route = NavRoutes.ListAdventure.route
        ),
        NavItem(
            deskripsi = "Mendaki",
            icon = painterResource(R.drawable.baseline_hiking_24),
            route = NavRoutes.GoHike.route
        ),
        NavItem(
            deskripsi = "Kalori",
            icon = painterResource(R.drawable.outline_steps_24),
            route = NavRoutes.CaloriesScreen.route
        ),
    )

    PeakFitTheme {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val currentRoute = currentDestination?.route

        // Logic menyembunyikan Bar pada rute tertentu
        val shouldHideBars = currentRoute?.let { route ->
            route == NavRoutes.NewAdventure.route ||
                    route.startsWith(NavRoutes.Map.route) ||
                    route == NavRoutes.Profile.route ||
                    route == NavRoutes.EditProfile.route ||
                    route == NavRoutes.TestAltitude.route ||
                    route.startsWith(NavRoutes.HikingEquipment.route)
        } ?: false

        Scaffold(
            modifier = Modifier.fillMaxSize(),

            // --- TOP BAR ---
            topBar = {
                if (!shouldHideBars) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.primary
                        ),
                        actions = {
                            IconButton(onClick = {
                                navController.navigate(NavRoutes.Profile.route)
                            }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.outline_account_circle_24),
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        },
                        // Modifier shadow sekarang akan dikenali karena import androidx.compose.ui.draw.shadow
                        modifier = Modifier.shadow(elevation = 2.dp)
                    )
                }
            },

            // --- BOTTOM BAR ---
            bottomBar = {
                if (!shouldHideBars) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        navItemList.forEach { navItem ->
                            val isSelected = currentDestination?.hierarchy?.any {
                                it.route == navItem.route
                            } == true

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(navItem.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        painter = navItem.icon,
                                        contentDescription = navItem.deskripsi,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                },
                                label = {
                                    Text(
                                        text = navItem.deskripsi,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            AppNavGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}