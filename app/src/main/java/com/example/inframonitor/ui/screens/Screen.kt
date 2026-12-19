package com.example.inframonitor.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isTopLevel: Boolean = false,
    val badgeCount: Int? = null,
    val hasNews: Boolean = false
) {
    data object Dashboard : Screen(
        route = "dashboard",
        title = "Inicio",
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        isTopLevel = true
    )

    data object Containers : Screen(
        route = "containers",
        title = "Servicios",
        selectedIcon = Icons.Filled.Layers,
        unselectedIcon = Icons.Outlined.Layers,
        isTopLevel = true
    )

    data object Alerts : Screen(
        route = "alerts",
        title = "Alertas",
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        isTopLevel = true,
        hasNews = true
    )

    data object Servers : Screen(
        route = "servers",
        title = "Servidores",
        selectedIcon = Icons.Filled.Dns,
        unselectedIcon = Icons.Outlined.Dns,
        isTopLevel = true
    )

    data object More : Screen(
        route = "more",
        title = "Más",
        selectedIcon = Icons.Filled.Menu,
        unselectedIcon = Icons.Outlined.Menu,
        isTopLevel = true
    )

    // Secondary / sub-screens accessed via More or navigation
    data object Logs : Screen(
        route = "logs",
        title = "Registros",
        selectedIcon = Icons.Filled.Description,
        unselectedIcon = Icons.Outlined.Description,
        isTopLevel = false
    )

    data object Diagnostics : Screen(
        route = "diagnostics",
        title = "Salud",
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        isTopLevel = false
    )
}
