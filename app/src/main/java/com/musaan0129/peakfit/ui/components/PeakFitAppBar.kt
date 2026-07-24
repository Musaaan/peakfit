package com.musaan0129.peakfit.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

        // Logic menyembunyikan Bar pada rute tertentu (Menggunakan startsWith untuk Map)
        val shouldHideBars = currentRoute?.let { route ->
            route == NavRoutes.NewAdventure.route ||
                    route.startsWith(NavRoutes.Map.route) ||
                    route == NavRoutes.Profile.route ||
                    route == NavRoutes.EditProfile.route ||
                    route == NavRoutes.TestAltitude.route ||
                    route.startsWith(NavRoutes.HikingEquipment.route)
        } ?: false

        // --- TEMA WARNA HIJAU MODERN ---
        val isDark = isSystemInDarkTheme()
        val accentGreen = if (isDark) Color(0xFF4CAF50) else Color(0xFF2E7D32)
        val textColorPrimary = if (isDark) Color.White else Color(0xFF1A1A1A)
        val inactiveColor = if (isDark) Color.White.copy(alpha = 0.4f) else Color.DarkGray.copy(alpha = 0.5f)
        val barBgColor = if (isDark) Color(0xFF121212) else Color.White

        Scaffold(
            modifier = Modifier.fillMaxSize(),

            // --- TOP BAR ---
            topBar = {
                if (!shouldHideBars) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "PEAKFIT", // Diganti menjadi kapital & lebih tegas
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 3.sp,
                                color = accentGreen // Memakai warna hijau aksen
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = barBgColor,
                            titleContentColor = accentGreen
                        ),
                        actions = {
                            IconButton(onClick = {
                                navController.navigate(NavRoutes.Profile.route)
                            }) {
                                Icon(
                                    painter = painterResource(id = R.drawable.outline_account_circle_24),
                                    contentDescription = "Profile",
                                    tint = textColorPrimary, // Mengikuti tema light/dark
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        },
                        modifier = Modifier.shadow(elevation = 4.dp)
                    )
                }
            },

            // --- BOTTOM BAR ---
            bottomBar = {
                if (!shouldHideBars) {
                    NavigationBar(
                        containerColor = barBgColor,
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
                                        modifier = Modifier.size(26.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = navItem.deskripsi,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accentGreen, // Hijau saat aktif
                                    selectedTextColor = accentGreen, // Teks hijau saat aktif
                                    unselectedIconColor = inactiveColor,
                                    unselectedTextColor = inactiveColor,
                                    indicatorColor = accentGreen.copy(alpha = 0.15f) // Background "Pil" hijau transparan
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            // KUNCI PERBAIKAN: innerPadding kembali digunakan secara utuh agar tombol di layar tidak tertimpa
            AppNavGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}