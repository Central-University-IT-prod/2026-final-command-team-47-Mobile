package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.EcosystemAction
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockEcosystemDataSource @Inject constructor(
    private val mockCardsDataSource: MockCardsDataSource
) {

    private val actions = listOf(
        EcosystemAction("partner_1", "Партнёрская акция", listOf("c1", "c2")),
        EcosystemAction("partner_2", "Специальное предложение", listOf("c3"))
    )

    fun getAvailableActions() = flowOf(actions)

    suspend fun performAction(actionId: String): Result<List<Card>> {
        val action = actions.find { it.id == actionId } ?: return Result.failure(IllegalArgumentException("Unknown action"))
        val cards = action.rewardCardIds.mapNotNull { id ->
            mockCardsDataSource.mockCards.find { it.id == id }
        }
        // Unlock reward cards in the collection so they appear in CollectionScreen
        cards.forEach { card -> mockCardsDataSource.unlockCard(card.id) }
        return Result.success(cards.map { it.copy(isLocked = false) })
    }
}
