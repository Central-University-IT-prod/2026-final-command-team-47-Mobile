package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StartMatchUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    operator fun invoke(
        playerHand: List<Card>,
        matchMode: MatchMode = MatchMode.NORMAL,
        vsBot: Boolean = false,
        difficulty: String? = null,
        friendId: String? = null
    ): Flow<MatchState> =
        repository.startMatch(playerHand, matchMode, vsBot, difficulty, friendId)
}
