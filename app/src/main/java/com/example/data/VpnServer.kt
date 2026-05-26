package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.net.URLDecoder
import android.util.Base64
import java.nio.charset.StandardCharsets

@Entity(tableName = "vpn_servers")
data class VpnServer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val protocol: String, // "vless", "ss", "trojan"
    val address: String,
    val port: Int,
    val secret: String, // UUID, password, or base64 key
    val rawUrl: String,
    val pingMs: Int? = null, // latency in ms
    val isSelected: Boolean = false
) {
    companion object {
        fun parseFromUrl(url: String): VpnServer? {
            val trimmedUrl = url.trim()
            if (trimmedUrl.isBlank()) return null

            try {
                // Support parsing formats:
                // vless://uuid@host:port?query#label
                // trojan://password@host:port?query#label
                // ss://base64_encoded_auth@host:port#label OR ss://base64(method:password@host:port)
                val protocolIndex = trimmedUrl.indexOf("://")
                if (protocolIndex == -1) return null
                
                val protocol = trimmedUrl.substring(0, protocolIndex).lowercase()
                if (protocol != "vless" && protocol != "ss" && protocol != "trojan") return null

                var content = trimmedUrl.substring(protocolIndex + 3)
                
                // Parse label if there is a '#' at the end
                var label = ""
                val hashIndex = content.lastIndexOf('#')
                if (hashIndex != -1) {
                    label = URLDecoder.decode(content.substring(hashIndex + 1), "UTF-8")
                    content = content.substring(0, hashIndex)
                }

                // Parse standard attributes
                var secret = ""
                var address = ""
                var port = 1080

                if (protocol == "ss" && !content.contains("@")) {
                    // This is a fully base64-encoded SS link style: ss://[base64]
                    try {
                        val decodedBytes = Base64.decode(content, Base64.DEFAULT)
                        val decodedContent = String(decodedBytes, StandardCharsets.UTF_8)
                        // Should be method:password@host:port
                        if (decodedContent.contains("@")) {
                            val parts = decodedContent.split("@")
                            val credentials = parts[0]
                            val socket = parts[1]
                            
                            secret = credentials // method:password
                            if (socket.contains(":")) {
                                val sockParts = socket.split(":")
                                address = sockParts[0]
                                port = sockParts[1].toIntOrNull() ?: 1080
                            } else {
                                address = socket
                            }
                        } else {
                            // Raw config string fallback
                            address = "shadowsocks.server"
                            secret = content
                        }
                    } catch (e: Exception) {
                        return null
                    }
                } else {
                    // Standard format: [secret]@[address]:[port][?queries]
                    val atIndex = content.indexOf('@')
                    if (atIndex == -1) return null
                    
                    secret = content.substring(0, atIndex)
                    var remainder = content.substring(atIndex + 1)
                    
                    // Remove query parameters if any
                    val questionIndex = remainder.indexOf('?')
                    if (questionIndex != -1) {
                        remainder = remainder.substring(0, questionIndex)
                    }

                    if (remainder.contains(":")) {
                        val hostPortParts = remainder.split(":")
                        address = hostPortParts[0]
                        port = hostPortParts[1].toIntOrNull() ?: 1080
                    } else {
                        address = remainder
                    }
                }

                if (label.isBlank()) {
                    label = "${protocol.uppercase()} Server ($address)"
                }

                return VpnServer(
                    name = label,
                    protocol = protocol,
                    address = address,
                    port = port,
                    secret = secret,
                    rawUrl = trimmedUrl
                )
            } catch (e: Exception) {
                e.printStackTrace()
                return null
            }
        }
    }
}
