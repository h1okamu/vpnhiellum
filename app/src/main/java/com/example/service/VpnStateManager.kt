package com.example.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.data.VpnServer

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

object VpnStateManager {
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _selectedServer = MutableStateFlow<VpnServer?>(null)
    val selectedServer: StateFlow<VpnServer?> = _selectedServer.asStateFlow()

    // Real-time telemetry speed estimates
    private val _downloadSpeed = MutableStateFlow("0.0 B/s")
    val downloadSpeed: StateFlow<String> = _downloadSpeed.asStateFlow()

    private val _uploadSpeed = MutableStateFlow("0.0 B/s")
    val uploadSpeed: StateFlow<String> = _uploadSpeed.asStateFlow()

    private val _totalDataUsed = MutableStateFlow("0.00 MB")
    val totalDataUsed: StateFlow<String> = _totalDataUsed.asStateFlow()

    private val _durationSeconds = MutableStateFlow(0)
    val durationSeconds: StateFlow<Int> = _durationSeconds.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun updateConnectionState(state: ConnectionState) {
        _connectionState.value = state
        if (state == ConnectionState.DISCONNECTED) {
            updateTelemetry("0.0 B/s", "0.0 B/s")
            _totalDataUsed.value = "0.00 MB"
            resetTimer()
        }
    }

    fun setSelectedServer(server: VpnServer?) {
        _selectedServer.value = server
    }

    fun updateTelemetry(down: String, up: String) {
        _downloadSpeed.value = down
        _uploadSpeed.value = up
    }

    fun updateTotalData(data: String) {
        _totalDataUsed.value = data
    }

    fun setDuration(seconds: Int) {
        _durationSeconds.value = seconds
    }

    fun setError(message: String?) {
        _errorMessage.value = message
        if (message != null) {
            _connectionState.value = ConnectionState.ERROR
        }
    }

    private fun resetTimer() {
        _durationSeconds.value = 0
    }
}
