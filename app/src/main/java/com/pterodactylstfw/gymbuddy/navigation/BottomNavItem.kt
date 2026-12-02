package com.pterodactylstfw.gymbuddy.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    // dashboard
    object Dashboard : BottomNavItem("dashboard", "Home", Icons.Filled.Home, Icons.Outlined.Home)

    // statistici
    object Stats : BottomNavItem("stats", "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart)

    // catalog exercitii
    object Catalog : BottomNavItem("catalog", "Library", Icons.Filled.Search, Icons.Outlined.Search)

    // feed
    object Social : BottomNavItem("social", "Friends", Icons.Filled.Groups, Icons.Outlined.Groups)

    // profil
    object Profile : BottomNavItem("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}
