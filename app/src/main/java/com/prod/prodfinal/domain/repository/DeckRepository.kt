package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.Deck
import kotlinx.coroutines.flow.Flow

interface DeckRepository {

    /**
     * Returns a shared [Flow] of all decks belonging to the current player.
     *
     * Network-only (no local cache). On error, emits an empty list — the caller should present
     * an empty state rather than retrying automatically. Re-fetches when any mutating operation
     * (`saveDeck`, `createDeck`, `deleteDeck`, `setActiveDeckId`) completes successfully.
     */
    fun getDecks(): Flow<List<Deck>>

    /** Returns the deck with [id], or null if it does not exist. */
    fun getDeck(id: String): Flow<Deck?>

    /**
     * Returns the currently active deck, falling back to the first available deck, then to an
     * empty [Deck] if no decks exist. Never emits null.
     */
    fun getActiveDeck(): Flow<Deck>

    /**
     * Marks [id] as the active deck both locally (SharedPreferences) and on the server.
     * Triggers a deck list refresh on success. Fire-and-forget — errors are logged, not thrown.
     */
    fun setActiveDeckId(id: String)

    /**
     * Saves an existing deck's name and card list to the server.
     * Triggers a deck list refresh on success. Fire-and-forget.
     */
    fun saveDeck(id: String, name: String, cardIds: List<String>)

    /**
     * Creates a new empty deck on the server, saves its ID as the active deck, and returns the
     * new deck ID. Returns an empty string on error.
     */
    suspend fun createDeck(name: String): String

    /** Deletes the deck with [id] from the server and refreshes the deck list. Fire-and-forget. */
    fun deleteDeck(id: String)

    /** Triggers an immediate re-fetch of decks from the server. */
    fun refresh()
}
