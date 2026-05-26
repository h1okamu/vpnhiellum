package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class VpnServerRepository(private val dao: VpnServerDao) {
    val allServers: Flow<List<VpnServer>> = dao.getAllServers()
    val selectedServerFlow: Flow<VpnServer?> = dao.getSelectedServerFlow()

    suspend fun getSelectedServer(): VpnServer? = dao.getSelectedServer()

    suspend fun insertServer(server: VpnServer): Long = dao.insertServer(server)

    suspend fun updateServer(server: VpnServer) = dao.updateServer(server)

    suspend fun deleteServer(server: VpnServer) = dao.deleteServer(server)

    suspend fun selectServer(serverId: Int) = dao.selectServer(serverId)

    suspend fun seedDefaultServersIfEmpty() {
        try {
            val currentList = allServers.first()
            if (currentList.isEmpty()) {
                val defaults = listOf(
                    VpnServer(
                        name = "⚡ Frankfurt Elite - High Speed",
                        protocol = "vless",
                        address = "de.fastvpn.net",
                        port = 443,
                        secret = "7a9bcd45-eab2-4bbf-88df-654cf32ea15d",
                        rawUrl = "vless://7a9bcd45-eab2-4bbf-88df-654cf32ea15d@de.fastvpn.net:443?security=tls&type=tcp#%E2%9A%A1%20Frankfurt%20Elite%20-%20High%20Speed",
                        pingMs = 28,
                        isSelected = true
                    ),
                    VpnServer(
                        name = "☁️ New York City - Standard",
                        protocol = "ss",
                        address = "us-east.secureconnect.io",
                        port = 8388,
                        secret = "Y2hhY2hhMjAtaWV0Zi1wb2x5MTMwNTo2NTRhYmNkMTM=",
                        rawUrl = "ss://Y2hhY2hhMjAtaWV0Zi1wb2x5MTMwNTo2NTRhYmNkMTM=@us-east.secureconnect.io:8388#%E2%98%81%EF%B8%8F%20New%20York%20City%20-%20Standard",
                        pingMs = 74
                    ),
                    VpnServer(
                        name = "🌸 Tokyo Zen - Low Latency",
                        protocol = "trojan",
                        address = "jp.tokyo-routing.xyz",
                        port = 443,
                        secret = "tokyo_pass_secure_928",
                        rawUrl = "trojan://tokyo_pass_secure_928@jp.tokyo-routing.xyz:443?sni=jp.tokyo-routing.xyz#%F0%9F%8C%B8%20Tokyo%20Zen%20-%20Low%20Latency",
                        pingMs = 45
                    )
                )
                for (server in defaults) {
                    dao.insertServer(server)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
