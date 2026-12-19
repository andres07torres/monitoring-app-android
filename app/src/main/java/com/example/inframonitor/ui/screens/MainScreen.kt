package com.example.inframonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.inframonitor.R
import com.example.inframonitor.data.models.ServerConfig
import com.example.inframonitor.ui.components.AppBottomBar
import com.example.inframonitor.ui.theme.*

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
        Screen.Alerts,
        Screen.Servers,
        Screen.More
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelRoute = items.any { it.route == currentRoute }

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
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(if (selected) screen.selectedIcon else screen.unselectedIcon, contentDescription = screen.title) },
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
                            if (isTopLevelRoute) {
                                Box(modifier = Modifier.padding(start = 16.dp, end = 8.dp)) {
                                    AppLogo()
                                }
                            } else {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver",
                                        tint = TextPrimary
                                    )
                                }
                            }
                        }
                    },
                    title = {
                        val titleText = when (currentRoute) {
                            Screen.Dashboard.route -> "InfraMonitor"
                            Screen.Containers.route -> "Servicios"
                            Screen.Alerts.route -> "Alertas"
                            Screen.Servers.route -> "Servidores"
                            Screen.More.route -> "Más"
                            Screen.Logs.route -> "Registros"
                            Screen.Diagnostics.route -> "Salud y Diagnóstico"
                            else -> "InfraMonitor"
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.5).sp,
                                color = TextPrimary
                            )
                        )
                    },
                    actions = {
                        if (!isWideScreen) {
                            if (isTopLevelRoute && currentRoute != Screen.More.route) {
                                IconButton(onClick = onLogout) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión", tint = TextSecondary)
                                }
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
                    AppBottomBar(
                        navController = navController,
                        currentRoute = currentRoute,
                        items = items
                    )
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
                        composable(Screen.Alerts.route) { AlertsScreen(serverId = currentServer?.id) }
                        composable(Screen.Servers.route) {
                            ServerManagementScreen(
                                servers = servers,
                                currentServer = currentServer,
                                onSelectServer = onSelectServer,
                                onDeleteServer = onDeleteServer,
                                onAddServerClick = onAddServerClick
                            )
                        }
                        composable(Screen.More.route) {
                            MoreScreen(
                                currentServer = currentServer,
                                onNavigateToLogs = {
                                    navController.navigate(Screen.Logs.route)
                                },
                                onNavigateToDiagnostics = {
                                    navController.navigate(Screen.Diagnostics.route)
                                },
                                onLogout = onLogout
                            )
                        }
                        composable(Screen.Logs.route) { LogsScreen(serverId = currentServer?.id) }
                        composable(Screen.Diagnostics.route) { DiagnosticsScreen(serverId = currentServer?.id) }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Vista Móvil (Vertical)", widthDp = 360, heightDp = 640)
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
