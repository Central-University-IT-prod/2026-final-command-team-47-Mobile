package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockShopDataSource @Inject constructor(
    private val mockCardsDataSource: MockCardsDataSource
) {

    private val boosterPacks = listOf(
        BoosterPack(
            id = "common_pack",
            name = "Обычный набор",
            price = 100,
            dropProbabilities = mapOf(
                CardRarity.COMMON to 0.7f,
                CardRarity.RARE to 0.25f,
                CardRarity.EPIC to 0.05f,
                CardRarity.LEGENDARY to 0f
            )
        ),
        BoosterPack(
            id = "premium_pack",
            name = "Премиум набор",
            price = 500,
            dropProbabilities = mapOf(
                CardRarity.COMMON to 0.3f,
                CardRarity.RARE to 0.45f,
                CardRarity.EPIC to 0.2f,
                CardRarity.LEGENDARY to 0.05f
            )
        )
    )

    fun getBoosterPacks() = flowOf(boosterPacks)

    suspend fun purchaseBooster(packId: String): Result<List<Card>> {
        val pack = boosterPacks.find { it.id == packId } ?: return Result.failure(IllegalArgumentException("Unknown pack"))
        // Pick locked cards first (simulates actually unlocking new cards); fill with unlocked if not enough
        val locked = mockCardsDataSource.mockCards.filter { it.isLocked }.shuffled()
        val unlocked = mockCardsDataSource.mockCards.filter { !it.isLocked }.shuffled()
        val selected = (locked + unlocked).take(5)
        // Unlock selected cards in the collection so they appear immediately in CollectionScreen
        selected.forEach { card -> mockCardsDataSource.unlockCard(card.id) }
        return Result.success(selected.map { it.copy(isLocked = false) })
    }
}
