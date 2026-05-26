package com.example.service

import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class MyVpnTileService : TileService() {

    companion object {
        fun updateTile(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    val componentName = ComponentName(context, MyVpnTileService::class.java)
                    requestListeningState(context.applicationContext, componentName)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    override fun onStartListening() {
        super.onStartListening()
        val tile = qsTile ?: return
        val state = VpnStateManager.connectionState.value
        
        when (state) {
            ConnectionState.CONNECTED -> {
                tile.state = Tile.STATE_ACTIVE
                val serverName = VpnStateManager.selectedServer.value?.name ?: "Protected"
                tile.label = "VPN Connected"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = serverName.take(15)
                }
            }
            ConnectionState.CONNECTING -> {
                tile.state = Tile.STATE_ACTIVE
                tile.label = "VPN Connecting"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Awaiting..."
                }
            }
            else -> {
                tile.state = Tile.STATE_INACTIVE
                tile.label = "VPN Client"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.subtitle = "Tap to connect"
                }
            }
        }
        tile.updateTile()
    }

    override fun onClick() {
        super.onClick()
        val currentState = VpnStateManager.connectionState.value
        
        if (currentState == ConnectionState.CONNECTED) {
            MyVpnService.stopVpn(this)
        } else if (currentState == ConnectionState.DISCONNECTED || currentState == ConnectionState.ERROR) {
            // Toggle VPN connection
            MyVpnService.startVpn(this)
        }
    }
}
