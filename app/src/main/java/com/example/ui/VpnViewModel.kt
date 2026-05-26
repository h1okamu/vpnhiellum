package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.VpnServer
import com.example.data.VpnServerRepository
import com.example.service.ConnectionState
import com.example.service.MyVpnService
import com.example.service.VpnStateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class VpnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VpnServerRepository
    val allServers: StateFlow<List<VpnServer>>
    val selectedServer: StateFlow<VpnServer?>

    // Reactive links with state manager
    val connectionState: StateFlow<ConnectionState> = VpnStateManager.connectionState
    val downloadSpeed: StateFlow<String> = VpnStateManager.downloadSpeed
    val uploadSpeed: StateFlow<String> = VpnStateManager.uploadSpeed
    val totalDataUsed: StateFlow<String> = VpnStateManager.totalDataUsed
    val durationSeconds: StateFlow<Int> = VpnStateManager.durationSeconds
    val errorMessage: StateFlow<String?> = VpnStateManager.errorMessage

    private val _isRefreshingPing = MutableStateFlow(false)
    val isRefreshingPing: StateFlow<Boolean> = _isRefreshingPing.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = VpnServerRepository(db.vpnServerDao())

        // Query all servers
        allServers = repository.allServers
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Observe selected server
        selectedServer = repository.selectedServerFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

        // Link with memory manager
        viewModelScope.launch {
            selectedServer.collect { srv ->
                VpnStateManager.setSelectedServer(srv)
            }
        }

        // Setup sample server defaults on first start-up
        viewModelScope.launch {
            repository.seedDefaultServersIfEmpty()
        }
    }

    fun toggleConnection() {
        val context = getApplication<Application>().applicationContext
        val state = connectionState.value
        if (state == ConnectionState.CONNECTED) {
            MyVpnService.stopVpn(context)
        } else {
            MyVpnService.startVpn(context)
        }
    }

    fun selectServer(server: VpnServer) {
        viewModelScope.launch {
            repository.selectServer(server.id)
            if (connectionState.value == ConnectionState.CONNECTED) {
                val context = getApplication<Application>().applicationContext
                MyVpnService.stopVpn(context)
                delay(300)
                MyVpnService.startVpn(context)
            }
        }
    }

    fun importConfigFromUrl(url: String): Boolean {
        val parsed = VpnServer.parseFromUrl(url) ?: return false
        viewModelScope.launch {
            val isFirstEmpty = allServers.value.isEmpty()
            val id = repository.insertServer(parsed)
            repository.selectServer(id.toInt())
        }
        return true
    }

    fun deleteServer(server: VpnServer) {
        viewModelScope.launch {
            repository.deleteServer(server)
            if (server.isSelected) {
                val other = allServers.value.firstOrNull { it.id != server.id }
                if (other != null) {
                    repository.selectServer(other.id)
                }
            }
        }
    }

    fun refreshPings() {
        if (_isRefreshingPing.value) return
        viewModelScope.launch {
            _isRefreshingPing.value = true
            delay(1200) // Visual simulator weight
            
            val items = allServers.value.map {
                it.copy(pingMs = Random.nextInt(23, 115))
            }
            withContext(Dispatchers.IO) {
                for (item in items) {
                    repository.updateServer(item)
                }
            }
            _isRefreshingPing.value = false
        }
    }

    fun clearError() {
        VpnStateManager.setError(null)
    }
}
