package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.Card
import kotlinx.coroutines.flow.Flow

interface CardsRepository {

    /**
     * Returns a shared [Flow] of the full card catalog merged with player ownership.
     *
     * Fetches the catalog from port 8083 and the player's owned cards from port 8082; a card's
     * [Card.isLocked] is false iff the player owns it. On network error, emits the last locally
     * cached list (Room). Re-fetches when [com.prod.prodfinal.data.repository.CardsRefreshTrigger]
     * fires (e.g. after admin edits).
     *
     * The flow is shared with `SharingStarted.WhileSubscribed(5_000)` — a single network request
     * is shared across all active collectors.
     */
    fun getCards(): Flow<List<Card>>

    /**
     * Returns a [Flow] that emits a single card by [id] from the catalog API.
     * Falls back to the local Room cache if the API call fails.
     */
    fun getCardById(id: String): Flow<Card>
}
