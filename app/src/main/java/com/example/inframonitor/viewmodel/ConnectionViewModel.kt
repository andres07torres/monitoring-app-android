package com.example.inframonitor.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inframonitor.data.ServerManager
import com.example.inframonitor.data.models.ServerConfig
import com.example.inframonitor.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

sealed class ConnectionTestState {
    object Idle : ConnectionTestState()
    object Testing : ConnectionTestState()
    data class Success(val message: String) : ConnectionTestState()
    data class Error(val message: String) : ConnectionTestState()
}

class ConnectionViewModel(application: Application) : AndroidViewModel(application) {
    private val serverManager = ServerManager(application)

    private val _isConfigured = MutableStateFlow<Boolean?>(null)
    val isConfigured: StateFlow<Boolean?> = _isConfigured.asStateFlow()

    private val _servers = MutableStateFlow<List<ServerConfig>>(emptyList())
    val servers: StateFlow<List<ServerConfig>> = _servers.asStateFlow()

    private val _currentServer = MutableStateFlow<ServerConfig?>(null)
    val currentServer: StateFlow<ServerConfig?> = _currentServer.asStateFlow()

    private val _testState = MutableStateFlow<ConnectionTestState>(ConnectionTestState.Idle)
    val testState: StateFlow<ConnectionTestState> = _testState.asStateFlow()

    init {
        viewModelScope.launch {
            serverManager.initAndMigrateIfNeeded()
            
            launch {
                serverManager.servers.collectLatest { list ->
                    _servers.value = list
                }
            }

            launch {
                serverManager.currentServer.collectLatest { active ->
                    _currentServer.value = active
                    if (active != null) {
                        RetrofitClient.updateBaseUrl(active.url)
                        RetrofitClient.updateApiKey(active.apiKey)
                        _isConfigured.value = true
                    } else {
                        _isConfigured.value = false
                    }
                }
            }
        }
    }

    fun verifyAndSaveServer(
        alias: String,
        url: String,
        apiKey: String,
        id: String? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _testState.value = ConnectionTestState.Testing
            val cleanUrl = url.trim()
            val cleanKey = apiKey.trim()

            if (cleanUrl.isBlank()) {
                val msg = "La URL del servidor no puede estar vacía"
                _testState.value = ConnectionTestState.Error(msg)
                onError(msg)
                return@launch
            }

            // Actualizar temporalmente RetrofitClient para probar la conexión
            RetrofitClient.updateBaseUrl(cleanUrl)
            RetrofitClient.updateApiKey(cleanKey)

            try {
                // 1. Intentar con /api/v1/auth/verify
                val verifyResponse = try {
                    RetrofitClient.instance.verifyAuth()
                } catch (e: Exception) {
                    null
                }

                if (verifyResponse != null && verifyResponse.isSuccessful && verifyResponse.body()?.authenticated == true) {
                    val body = verifyResponse.body()!!
                    val finalId = id ?: body.server_id.ifBlank { UUID.randomUUID().toString() }
                    val finalAlias = alias.ifBlank { body.server_name.ifBlank { "Servidor" } }

                    val newServer = ServerConfig(
                        id = finalId,
                        alias = finalAlias,
                        url = RetrofitClient.getBaseUrl(),
                        apiKey = cleanKey,
                        isCurrent = true
                    )

                    serverManager.saveServer(newServer)
                    _testState.value = ConnectionTestState.Success("¡Conexión verificada exitosamente!")
                    onSuccess()
                    return@launch
                }

                // 2. Fallback: Intentar con /api/v1/system/stats si la versión del agente aún no se ha reiniciado o no tiene /auth/verify
                val statsResponse = try {
                    RetrofitClient.instance.getSystemStats()
                } catch (e: Exception) {
                    null
                }

                if (statsResponse != null && statsResponse.isSuccessful && statsResponse.body() != null) {
                    val stats = statsResponse.body()!!
                    val finalId = id ?: stats.server_id?.ifBlank { null } ?: UUID.randomUUID().toString()
                    val finalAlias = alias.ifBlank { stats.server_name?.ifBlank { null } ?: "Servidor" }

                    val newServer = ServerConfig(
                        id = finalId,
                        alias = finalAlias,
                        url = RetrofitClient.getBaseUrl(),
                        apiKey = cleanKey,
                        isCurrent = true
                    )

                    serverManager.saveServer(newServer)
                    _testState.value = ConnectionTestState.Success("¡Conexión verificada exitosamente!")
                    onSuccess()
                    return@launch
                }

                // 3. Evaluar códigos de error devueltos
                val statusCode = verifyResponse?.code() ?: statsResponse?.code() ?: 0
                val msg = when (statusCode) {
                    401, 403 -> "Clave de API (X-API-Key) inválida. Revisa tu token."
                    404 -> "Servidor alcanzable pero no se encontró la API de InfraMonitor (HTTP 404). Revisa la URL."
                    else -> "No se pudo verificar el servidor (HTTP $statusCode). Revisa la URL y API Key."
                }
                _testState.value = ConnectionTestState.Error(msg)
                onError(msg)

                // Restaurar servidor activo si falló la verificación
                _currentServer.value?.let {
                    RetrofitClient.updateBaseUrl(it.url)
                    RetrofitClient.updateApiKey(it.apiKey)
                }

            } catch (e: Exception) {
                val msg = "Error de conexión: ${e.localizedMessage ?: "Servidor inalcanzable"}"
                _testState.value = ConnectionTestState.Error(msg)
                onError(msg)
                _currentServer.value?.let {
                    RetrofitClient.updateBaseUrl(it.url)
                    RetrofitClient.updateApiKey(it.apiKey)
                }
            }
        }
    }


    fun selectServer(serverId: String) {
        val target = _servers.value.find { it.id == serverId }
        if (target != null) {
            _currentServer.value = target.copy(isCurrent = true)
            _servers.value = _servers.value.map { 
                it.copy(isCurrent = (it.id == serverId)) 
            }
            RetrofitClient.updateBaseUrl(target.url)
            RetrofitClient.updateApiKey(target.apiKey)
        }
        viewModelScope.launch {
            serverManager.selectServer(serverId)
        }
    }


    fun deleteServer(serverId: String) {
        viewModelScope.launch {
            serverManager.deleteServer(serverId)
        }
    }

    fun resetTestState() {
        _testState.value = ConnectionTestState.Idle
    }

    fun logout() {
        viewModelScope.launch {
            serverManager.clearAll()
            RetrofitClient.updateApiKey(null)
            _isConfigured.value = false
        }
    }
}
