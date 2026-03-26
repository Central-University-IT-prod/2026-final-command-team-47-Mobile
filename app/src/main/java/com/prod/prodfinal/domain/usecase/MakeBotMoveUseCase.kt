package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import javax.inject.Inject

class MakeBotMoveUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(state: MatchState): MatchState =
        repository.makeBotMove(state)
}
