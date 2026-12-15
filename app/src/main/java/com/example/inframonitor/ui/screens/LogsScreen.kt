package com.example.inframonitor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inframonitor.data.network.WebSocketState
import com.example.inframonitor.ui.UiState
import com.example.inframonitor.viewmodel.LogsViewModel
import com.example.inframonitor.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    serverId: String? = null,
    logsViewModel: LogsViewModel = viewModel(key = serverId ?: "default")
) {
    val logsState by logsViewModel.uiState.collectAsState()
    val containersState by logsViewModel.containersState.collectAsState()
    val selectedContainerId by logsViewModel.selectedContainerId.collectAsState()
    val wsState by logsViewModel.wsState.collectAsState()

    LaunchedEffect(serverId) {
        if (!serverId.isNullOrBlank()) {
            logsViewModel.fetchContainersAndSelectFirst()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            logsViewModel.stopLiveLogsWebSocket()
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Background)) {
        Row(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Registros de Docker",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary
                    )
                )
                Text(
                    "Monitorización de eventos en tiempo real (WSS)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            com.example.inframonitor.ui.components.RefreshButton(onClick = { 
                selectedContainerId?.let { logsViewModel.startLiveLogsWebSocket(it) } 
            })
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            var selectedLogsCategory by remember { mutableStateOf("Todos") }
            val categories = listOf(
                "Todos",
                "Bases de Datos",
                "Películas y Media",
                "Nube y Archivos",
                "Servidores Web",
                "Aplicaciones Web"
            )

            if (containersState is UiState.Loading) {
                com.example.inframonitor.ui.components.SkeletonCard(height = 44)
            } else if (containersState is UiState.Success) {
                val containers = (containersState as UiState.Success).data
                val filteredContainers = when (selectedLogsCategory) {
                    "Bases de Datos" -> containers.filter { it.computedCategory == "DATABASE" || it.displayCategoryLabel == "Bases de Datos" }
                    "Películas y Media" -> containers.filter { it.computedCategory == "MEDIA" || it.displayCategoryLabel == "Películas y Media" }
                    "Nube y Archivos" -> containers.filter { it.computedCategory == "CLOUD" || it.displayCategoryLabel == "Nube y Archivos" }
                    "Servidores Web" -> containers.filter { it.computedCategory == "WEB" || it.displayCategoryLabel == "Servidores Web" }
                    "Aplicaciones Web" -> containers.filter { it.computedCategory == "APP" || it.displayCategoryLabel == "Aplicaciones Web" }
                    else -> containers
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Fila 1: Filtro por Categorías
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val isSelected = selectedLogsCategory == cat
                            Surface(
                                onClick = {
                                    selectedLogsCategory = cat
                                    val newFiltered = when (cat) {
                                        "Bases de Datos" -> containers.filter { it.computedCategory == "DATABASE" || it.displayCategoryLabel == "Bases de Datos" }
                                        "Películas y Media" -> containers.filter { it.computedCategory == "MEDIA" || it.displayCategoryLabel == "Películas y Media" }
                                        "Nube y Archivos" -> containers.filter { it.computedCategory == "CLOUD" || it.displayCategoryLabel == "Nube y Archivos" }
                                        "Servidores Web" -> containers.filter { it.computedCategory == "WEB" || it.displayCategoryLabel == "Servidores Web" }
                                        "Aplicaciones Web" -> containers.filter { it.computedCategory == "APP" || it.displayCategoryLabel == "Aplicaciones Web" }
                                        else -> containers
                                    }
                                    if (newFiltered.isNotEmpty() && newFiltered.none { it.id == selectedContainerId }) {
                                        logsViewModel.selectContainer(newFiltered.first().id)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Primary else Surface,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Primary else Outline),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        cat,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) Surface else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Fila 2: Chips de Contenedores de la categoría seleccionada
                    if (filteredContainers.isEmpty()) {
                        Text("No hay servicios en esta categoría.", color = TextMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 4.dp))
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredContainers) { container ->
                                FilterChip(
                                    selected = selectedContainerId == container.id,
                                    onClick = {
                                        logsViewModel.selectContainer(container.id)
                                    },
                                    label = { Text(container.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Primary,
                                        selectedLabelColor = Surface,
                                        containerColor = Surface,
                                        labelColor = TextPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        selectedBorderColor = Primary,
                                        borderColor = Outline,
                                        borderWidth = 1.dp,
                                        enabled = true,
                                        selected = selectedContainerId == container.id
                                    )
                                )
                            }
                        }
                    }
                }
            } else if (containersState is UiState.Error) {
                com.example.inframonitor.ui.components.ErrorStateCard(
                    message = (containersState as UiState.Error).message,
                    onRetry = { logsViewModel.fetchContainersAndSelectFirst() }
                )
            }

            
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val dotColor = when (wsState) {
                    is WebSocketState.Connected -> Success
                    is WebSocketState.Connecting -> Warning
                    is WebSocketState.Error -> Error
                    else -> TextMuted
                }
                val statusLabel = when (wsState) {
                    is WebSocketState.Connected -> "Transmisión WSS En Vivo (Cloudflare OK)"
                    is WebSocketState.Connecting -> "Conectando WebSocket WSS..."
                    is WebSocketState.Error -> (wsState as WebSocketState.Error).message
                    else -> "Transmisión Lista"
                }

                Box(modifier = Modifier.size(8.dp).background(dotColor, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text(statusLabel, color = dotColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            if (selectedContainerId == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Selecciona un contenedor para ver sus registros", 
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                when (val state = logsState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Primary)
                    }
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            Text("No hay registros disponibles", modifier = Modifier.align(Alignment.Center), color = TextMuted)
                        } else {
                            LogsList(state.data)
                        }
                    }
                    is UiState.Error -> {
                        com.example.inframonitor.ui.components.ErrorStateCard(
                            message = state.message,
                            onRetry = { selectedContainerId?.let { logsViewModel.startLiveLogsWebSocket(it) } },
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LogsList(logs: List<String>) {
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.size - 1)
        }
    }

    Card(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp)
            .fillMaxSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(logs) { log ->
                Text(
                    text = log,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp,
                        color = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
