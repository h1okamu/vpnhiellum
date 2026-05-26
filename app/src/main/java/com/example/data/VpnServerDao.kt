package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VpnServerDao {
    @Query("SELECT * FROM vpn_servers ORDER BY id DESC")
    fun getAllServers(): Flow<List<VpnServer>>

    @Query("SELECT * FROM vpn_servers WHERE isSelected = 1 LIMIT 1")
    suspend fun getSelectedServer(): VpnServer?

    @Query("SELECT * FROM vpn_servers WHERE isSelected = 1 LIMIT 1")
    fun getSelectedServerFlow(): Flow<VpnServer?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServer(server: VpnServer): Long

    @Update
    suspend fun updateServer(server: VpnServer)

    @Delete
    suspend fun deleteServer(server: VpnServer)

    @Query("UPDATE vpn_servers SET isSelected = 0")
    suspend fun deselectAll()

    @Query("UPDATE vpn_servers SET isSelected = :isSelected WHERE id = :id")
    suspend fun updateSelection(id: Int, isSelected: Boolean)

    @Transaction
    suspend fun selectServer(serverId: Int) {
        deselectAll()
        updateSelection(serverId, true)
    }
}
