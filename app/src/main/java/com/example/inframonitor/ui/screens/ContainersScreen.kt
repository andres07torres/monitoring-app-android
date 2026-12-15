package com.example.inframonitor.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inframonitor.data.models.ContainerResponse
import com.example.inframonitor.ui.UiState
import com.example.inframonitor.viewmodel.ContainersViewModel
import com.example.inframonitor.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContainersScreen(
    serverId: String? = null,
    viewModel: ContainersViewModel = viewModel(key = serverId ?: "default")
) {
    val uiState by viewModel.uiState.collectAsState()

    val lastModifiedId by viewModel.lastModifiedContainerId.collectAsState()
    val scrollTrigger by viewModel.scrollTrigger.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(serverId) {
        if (!serverId.isNullOrBlank()) {
            viewModel.fetchContainers(showLoading = true)
        }
    }


    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Background,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Background)
        ) {
            when (val state = uiState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Primary,
                        strokeWidth = 3.dp
                    )
                }
                is UiState.Success -> {
                    ContainersContent(state.data, viewModel, lastModifiedId, scrollTrigger)
                }
                is UiState.Error -> {
                    com.example.inframonitor.ui.components.ErrorStateCard(
                        message = state.message,
                        onRetry = { viewModel.fetchContainers() },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContainersContent(
    containers: List<ContainerResponse>,
    viewModel: ContainersViewModel,
    lastModifiedId: String? = null,
    scrollTrigger: Int = 0
) {
    var selectedFilter by remember { mutableStateOf("Todos") }
    val filters = listOf(
        "Todos",
        "Bases de Datos",
        "Películas y Media",
        "Nube y Archivos",
        "Servidores Web",
        "Aplicaciones Web",
        "Detenidos"
    )

    val filteredContainers = when (selectedFilter) {
        "Bases de Datos" -> containers.filter { it.computedCategory == "DATABASE" || it.displayCategoryLabel == "Bases de Datos" }
        "Películas y Media" -> containers.filter { it.computedCategory == "MEDIA" || it.displayCategoryLabel == "Películas y Media" }
        "Nube y Archivos" -> containers.filter { it.computedCategory == "CLOUD" || it.displayCategoryLabel == "Nube y Archivos" }
        "Servidores Web" -> containers.filter { it.computedCategory == "WEB" || it.displayCategoryLabel == "Servidores Web" }
        "Aplicaciones Web" -> containers.filter { it.computedCategory == "APP" || it.displayCategoryLabel == "Aplicaciones Web" }
        "Detenidos" -> containers.filter { !it.isRunning }
        else -> containers
    }



    val listState = rememberLazyListState()
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    var selectedContainer by remember { mutableStateOf<ContainerResponse?>(null) }

    LaunchedEffect(scrollTrigger, containers) {
        if (scrollTrigger > 0 && filteredContainers.isNotEmpty()) {
            listState.scrollToItem(0)
            listState.animateScrollToItem(0)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Servicios Docker",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary
                    )
                )
                Text(
                    "${filteredContainers.size} instancias Estandarizadas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            com.example.inframonitor.ui.components.RefreshButton(onClick = { viewModel.fetchContainers() })
        }

        androidx.compose.foundation.lazy.LazyRow(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { filter ->
                val isSelected = selectedFilter == filter
                Surface(
                    onClick = { selectedFilter = filter },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Primary else Surface,
                    border = BorderStroke(1.dp, if (isSelected) Primary else Outline),
                    modifier = Modifier.height(36.dp)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text(
                            filter,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Surface else TextPrimary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }


        if (filteredContainers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No hay servicios en esta categoría.",
                    color = TextMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredContainers, key = { it.id }) { container ->
                    ContainerItem(
                        container = container,
                        onToggle = {
                            viewModel.toggleContainer(container.id, container.status)
                        },
                        onClick = {
                            selectedContainer = container
                            showBottomSheet = true
                        }
                    )
                }
            }
        }

    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? androidx.fragment.app.FragmentActivity

    if (showBottomSheet && selectedContainer != null) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = Surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Outline) }
        ) {
            ContainerActionsContent(
                container = selectedContainer!!,
                onAction = { action ->
                    when (action) {
                        "restart" -> viewModel.restartContainer(selectedContainer!!.id)
                        "pause" -> viewModel.pauseContainer(selectedContainer!!.id, selectedContainer!!.isPaused)
                        "remove" -> {
                            if (activity != null) {
                                com.example.inframonitor.utils.BiometricAuthManager.promptBiometric(
                                    activity = activity,
                                    title = "Eliminar Contenedor",
                                    subtitle = "Confirma tu identidad para eliminar el contenedor ${selectedContainer!!.name}",
                                    onSuccess = {
                                        viewModel.removeContainer(selectedContainer!!.id)
                                    },
                                    onError = { err ->
                                        android.widget.Toast.makeText(context, err, android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                viewModel.removeContainer(selectedContainer!!.id)
                            }
                        }
                        else -> viewModel.toggleContainer(selectedContainer!!.id, selectedContainer!!.status)
                    }
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            showBottomSheet = false
                        }
                    }
                }
            )
        }
    }

}

@Composable
fun ContainerItem(
    container: ContainerResponse,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val isRunning = container.isRunning
    val isPaused = container.isPaused

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Surface),
        border = BorderStroke(1.dp, if (isRunning) Success.copy(alpha = 0.3f) else Outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isRunning) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(Success.copy(alpha = alpha), CircleShape)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (isRunning) Success else (if (isPaused) Accent else Error), CircleShape)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        container.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PrimarySoft
                        ) {
                            Text(
                                text = container.displayCategoryLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = Primary
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            "· ${container.id.take(12)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }


                Switch(
                    checked = isRunning,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Surface,
                        checkedTrackColor = Success,
                        uncheckedThumbColor = Surface,
                        uncheckedTrackColor = TextMuted.copy(alpha = 0.5f),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }

            if (isRunning) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MetricBadge("CPU", "${String.format(Locale.getDefault(), "%.1f", container.cpu_usage ?: 0.0)}%", Primary)
                    MetricBadge("RAM", "${String.format(Locale.getDefault(), "%.1f", container.ram_usage ?: 0.0)}%", Accent)
                }
            }
        }
    }
}

@Composable
fun MetricBadge(label: String, value: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ContainerActionsContent(container: ContainerResponse, onAction: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 40.dp, start = 24.dp, end = 24.dp)
    ) {
        Text(
            text = container.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = "Estado: ${container.status.uppercase()}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        HorizontalDivider(color = Outline, modifier = Modifier.padding(bottom = 16.dp))

        if (!container.isRunning) {
            ActionRow(Icons.Default.PlayArrow, "Iniciar instancia", Success) { onAction("start") }
        } else {
            ActionRow(Icons.Default.Stop, "Detener instancia", Error) { onAction("stop") }
        }

        ActionRow(Icons.Default.Refresh, "Reiniciar servicio", Accent) { onAction("restart") }

        val isPaused = container.isPaused
        ActionRow(
            if (isPaused) Icons.Default.PlayCircle else Icons.Default.Pause,
            if (isPaused) "Reanudar (Unpause)" else "Pausar instancia",
            Primary
        ) { onAction("pause") }

        ActionRow(Icons.Default.Delete, "Eliminar contenedor", Error) { onAction("remove") }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ContainersHeaderPreview() {
    InfraMonitorTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Background)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Servicios Docker",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary
                    )
                )
                Text(
                    "4 instancias detectadas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            com.example.inframonitor.ui.components.RefreshButton(onClick = {})
        }
    }
}

@Composable
fun ActionRow(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}
