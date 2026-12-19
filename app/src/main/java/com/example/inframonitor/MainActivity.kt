package com.example.inframonitor

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.inframonitor.data.billing.EntitlementManager
import com.example.inframonitor.ui.components.PaywallDialog
import com.example.inframonitor.ui.screens.ConnectionScreen
import com.example.inframonitor.ui.screens.MainScreen
import com.example.inframonitor.ui.screens.Screen
import com.example.inframonitor.ui.theme.InfraMonitorTheme
import com.example.inframonitor.viewmodel.ConnectionViewModel
import com.example.inframonitor.worker.AlertWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import java.util.concurrent.TimeUnit

class MainActivity : FragmentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permiso de notificaciones procesado por el usuario
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        requestNotificationPermission()
        lifecycleScope.launch(Dispatchers.IO) {
            scheduleAlertWorker()
        }

        setContent {
            InfraMonitorTheme {
                val connectionViewModel: ConnectionViewModel = viewModel()
                val isConfigured by connectionViewModel.isConfigured.collectAsStateWithLifecycle()
                val servers by connectionViewModel.servers.collectAsStateWithLifecycle()
                val currentServer by connectionViewModel.currentServer.collectAsStateWithLifecycle()
                val testState by connectionViewModel.testState.collectAsStateWithLifecycle()

                val entitlementManager = remember { EntitlementManager(applicationContext) }
                val isPro by entitlementManager.isPro.collectAsStateWithLifecycle(initialValue = false)
                val scope = rememberCoroutineScope()

                var showAddServerScreen by remember { mutableStateOf(false) }
                var returnToRoute by remember { mutableStateOf<String>(Screen.Dashboard.route) }
                var showPaywallDialog by remember { mutableStateOf(false) }
                var paywallTitle by remember { mutableStateOf("Servidores Ilimitados") }

                if (showPaywallDialog) {
                    PaywallDialog(
                        featureTitle = paywallTitle,
                        isProActive = isPro,
                        onToggleDebugPro = { enabled ->
                            scope.launch {
                                entitlementManager.setDebugProEnabled(enabled)
                            }
                        },
                        onDismiss = { showPaywallDialog = false }
                    )
                }

                when {
                    isConfigured == null -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    isConfigured == false || showAddServerScreen -> {
                        ConnectionScreen(
                            initialAlias = "",
                            initialUrl = "",
                            initialApiKey = "",
                            testState = testState,
                            onSaveServer = { alias, url, apiKey ->
                                connectionViewModel.verifyAndSaveServer(
                                    alias = alias,
                                    url = url,
                                    apiKey = apiKey,
                                    onSuccess = {
                                        showAddServerScreen = false
                                    }
                                )
                            },
                            onBack = if (isConfigured == true) {
                                { showAddServerScreen = false }
                            } else null
                        )
                    }
                    else -> {
                        MainScreen(
                            servers = servers,
                            currentServer = currentServer,
                            initialRoute = returnToRoute,
                            onSelectServer = { serverId ->
                                connectionViewModel.selectServer(serverId)
                            },
                            onDeleteServer = { serverId ->
                                connectionViewModel.deleteServer(serverId)
                            },
                            onAddServerClick = {
                                if (!isPro && servers.size >= entitlementManager.getMaxSavedServers(false)) {
                                    paywallTitle = "Servidores Ilimitados"
                                    showPaywallDialog = true
                                } else {
                                    connectionViewModel.resetTestState()
                                    returnToRoute = Screen.Servers.route
                                    showAddServerScreen = true
                                }
                            },
                            onLogout = {
                                connectionViewModel.logout()
                            }
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun scheduleAlertWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val alertRequest = PeriodicWorkRequestBuilder<AlertWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "AlertWorker",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            alertRequest
        )
    }
}
