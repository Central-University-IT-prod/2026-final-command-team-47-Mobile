package com.prod.prodfinal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.prod.prodfinal.data.local.entity.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {

    @Query("SELECT * FROM player LIMIT 1")
    fun getPlayer(): Flow<PlayerEntity?>

    @Query("SELECT * FROM player WHERE id = :playerId")
    fun getPlayer(playerId: Long): Flow<PlayerEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: PlayerEntity)

    @Upsert
    suspend fun upsertPlayer(player: PlayerEntity)

    @Query("DELETE FROM player")
    suspend fun deletePlayer()
}
