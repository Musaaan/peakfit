package com.musaan0129.peakfit.navigation

sealed class NavRoutes(val route: String) {
    data object ListAdventure : NavRoutes("list_adventure")

    data object GoHike : NavRoutes("go_hike")
    data object CaloriesScreen : NavRoutes("CaloriesScreen")
    data object Profile : NavRoutes("profile")
    data object NewAdventure : NavRoutes("new_adventure")
    data object EditProfile : NavRoutes("edit_profile")

    data object RouteSelection : NavRoutes("route_selection")

    data object TestAltitude : NavRoutes("test_altitude")

    object Map : NavRoutes("map?x={x}&y={y}")

    data object HikingEquipment : NavRoutes("hiking_equipment")
}

