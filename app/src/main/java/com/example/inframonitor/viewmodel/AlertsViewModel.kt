package com.example.inframonitor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inframonitor.data.models.AlertResponse
import com.example.inframonitor.data.network.RetrofitClient
import com.example.inframonitor.ui.UiState
import com.example.inframonitor.utils.NetworkErrorMapper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlertsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<AlertResponse>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<AlertResponse>>> = _uiState.asStateFlow()

    init {
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                fetchAlerts()
                delay(15000) // Optimized interval for efficiency and lighter resource usage
            }
        }
    }

    fun fetchAlerts() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val response = RetrofitClient.instance.getAlerts()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = UiState.Success(response.body()!!)
                } else {
                    _uiState.value = UiState.Error(NetworkErrorMapper.parseResponseError(response))
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error(NetworkErrorMapper.parseThrowable(e))
            }
        }
    }
}
