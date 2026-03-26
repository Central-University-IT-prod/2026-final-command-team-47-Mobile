package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchState
import kotlinx.coroutines.flow.Flow

/** Abstraction over the local bot game engine used as fallback when no PvP opponent is found. */
interface BotMatchDataSource {
    fun startMatch(playerHand: List<Card>): Flow<MatchState>
    fun makeMove(cardId: String, row: Int, col: Int, playerCards: List<Card>): MatchState
    suspend fun makeBotMove(state: MatchState): MatchState
}
