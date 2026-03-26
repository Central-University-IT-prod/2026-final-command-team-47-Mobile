package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockCardsDataSource @Inject constructor() {

    val mockCards: List<Card> = listOf(
        Card("c1", "Тестовая карта 1", top = 5, bottom = 5, left = 5, right = 5, rarity = CardRarity.COMMON),
        Card("c2", "Тестовая карта 2", top = 7, bottom = 6, left = 4, right = 3, rarity = CardRarity.RARE),
        Card("c3", "Тестовая карта 3", top = 6, bottom = 4, left = 4, right = 6, rarity = CardRarity.RARE),
        Card("c4", "Тестовая карта 4", top = 8, bottom = 5, left = 7, right = 4, rarity = CardRarity.EPIC),
        Card("c5", "Тестовая карта 5", top = 9, bottom = 6, left = 6, right = 3, rarity = CardRarity.EPIC, isLocked = true)
    )

    private val _cards = MutableStateFlow(mockCards)

    fun getCards(): Flow<List<Card>> = _cards.asStateFlow()

    fun getCardById(id: String): Flow<Card> = flowOf(mockCards).map { cards ->
        cards.first { it.id == id }
    }

    fun overrideCard(cardId: String, top: Int, bottom: Int, left: Int, right: Int) {
        _cards.value = _cards.value.map { card ->
            if (card.id == cardId) card.copy(top = top, bottom = bottom, left = left, right = right)
            else card
        }
    }

    /** Unlock a locked card so it appears in the player's active collection. */
    fun unlockCard(cardId: String) {
        _cards.value = _cards.value.map { card ->
            if (card.id == cardId && card.isLocked) card.copy(isLocked = false)
            else card
        }
    }
}
