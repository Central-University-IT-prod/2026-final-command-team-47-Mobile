package com.prod.prodfinal.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.prod.prodfinal.data.local.entity.DeckEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {

    @Query("SELECT * FROM decks")
    fun getAllDecks(): Flow<List<DeckEntity>>

    @Query("SELECT * FROM decks LIMIT 1")
    fun getDeck(): Flow<DeckEntity?>

    @Query("SELECT * FROM decks WHERE id = :deckId")
    fun getDeckById(deckId: Long): Flow<DeckEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity)

    @Upsert
    suspend fun upsertDeck(deck: DeckEntity)

    @Transaction
    @Upsert
    suspend fun upsertAll(decks: List<DeckEntity>)

    @Delete
    suspend fun deleteDeck(deck: DeckEntity)

    @Query("DELETE FROM decks")
    suspend fun deleteAllDecks()
}
