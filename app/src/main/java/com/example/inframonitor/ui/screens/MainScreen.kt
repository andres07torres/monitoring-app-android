package com.example.inframonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.inframonitor.R
import com.example.inframonitor.data.models.ServerConfig
import com.example.inframonitor.ui.theme.*

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Resumen", Icons.Default.Dashboard)
    data object Containers : Screen("containers", "Servicios", Icons.Default.Layers)
    data object Logs : Screen("logs", "Registros", Icons.Default.Description)
    data object Alerts : Screen("alerts", "Alertas", Icons.Default.Notifications)
    data object Diagnostics : Screen("diagnostics", "Salud", Icons.Default.Build)
    data object Servers : Screen("servers", "Servidores", Icons.Default.Dns)
}

@Composable
fun AppLogo(size: Int = 32, iconSize: Int = 20) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Image(
            painter = painterResource(id = R.drawable.logo_orquestador),
            contentDescription = "Logo Orquestador",
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    servers: List<ServerConfig> = emptyList(),
    currentServer: ServerConfig? = null,
    onSelectServer: (String) -> Unit = {},
    onDeleteServer: (String) -> Unit = {},
    onAddServerClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    initialRoute: String = Screen.Dashboard.route
) {
    val navController = rememberNavController()
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp > 600

    val items = listOf(
        Screen.Dashboard,
        Screen.Containers,
        Screen.Logs,
        Screen.Alerts,
        Screen.Diagnostics,
        Screen.Servers
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Row(modifier = Modifier.fillMaxSize()) {
        if (isWideScreen) {
            NavigationRail(
                containerColor = Surface,
                header = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppLogo(size = 36, iconSize = 22)
                        Spacer(modifier = Modifier.height(8.dp))
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.Logout, "Cerrar Sesión", tint = TextSecondary)
                        }
                    }
                },
                modifier = Modifier.width(96.dp)
            ) {
                Spacer(modifier = Modifier.weight(1f))
                items.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationRailItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = {
                            Text(
                                screen.title,
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = Primary,
                            indicatorColor = PrimarySoft,
                            unselectedIconColor = TextMuted
                        )
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        if (!isWideScreen) {
                            Box(modifier = Modifier.padding(start = 16.dp, end = 8.dp)) {
                                AppLogo()
                            }
                        }
                    },
                    title = {
                        Text(
                            text = "InfraMonitor",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                                color = TextPrimary
                            )
                        )
                    },
                    actions = {
                        if (!isWideScreen) {
                            IconButton(onClick = onLogout) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión", tint = TextSecondary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Surface,
                        titleContentColor = TextPrimary
                    ),
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = Surface,
                        tonalElevation = 8.dp
                    ) {
                        items.forEach { screen ->
                            val selected = currentRoute == screen.route
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        screen.icon,
                                        contentDescription = screen.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        screen.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 9.sp
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                },
                                selected = selected,
                                alwaysShowLabel = true,
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Primary,
                                    selectedTextColor = Primary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = PrimarySoft
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(Background)
            ) {
                HorizontalDivider(color = Outline.copy(alpha = 0.5f))
                key(currentServer?.id, initialRoute) {
                    NavHost(
                        navController = navController,
                        startDestination = initialRoute,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Screen.Dashboard.route) { DashboardScreen(serverId = currentServer?.id) }
                        composable(Screen.Containers.route) { ContainersScreen(serverId = currentServer?.id) }
                        composable(Screen.Logs.route) { LogsScreen(serverId = currentServer?.id) }
                        composable(Screen.Alerts.route) { AlertsScreen(serverId = currentServer?.id) }
                        composable(Screen.Diagnostics.route) { DiagnosticsScreen(serverId = currentServer?.id) }
                        composable(Screen.Servers.route) {
                            ServerManagementScreen(
                                servers = servers,
                                currentServer = currentServer,
                                onSelectServer = onSelectServer,
                                onDeleteServer = onDeleteServer,
                                onAddServerClick = onAddServerClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Vista Móvil (Vertical)")
@Composable
fun MainScreenPhonePreview() {
    InfraMonitorTheme {
        MainScreen()
    }
}

@Preview(showBackground = true, device = Devices.TABLET, name = "Vista Tablet (Adaptativa)")
@Composable
fun MainScreenTabletPreview() {
    InfraMonitorTheme {
        MainScreen()
    }
}
