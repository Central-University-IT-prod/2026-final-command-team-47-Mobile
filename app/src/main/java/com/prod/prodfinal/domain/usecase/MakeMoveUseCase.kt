package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import javax.inject.Inject

class MakeMoveUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(cardId: String, row: Int, col: Int, playerCards: List<Card>): MatchState =
        repository.makeMove(cardId, row, col, playerCards)
}
