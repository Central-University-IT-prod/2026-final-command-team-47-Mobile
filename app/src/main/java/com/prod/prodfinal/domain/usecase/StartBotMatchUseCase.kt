package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.repository.MatchRepository
import javax.inject.Inject

class StartBotMatchUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(playerHand: List<Card>) {
        repository.startBotMatch(playerHand)
    }
}
