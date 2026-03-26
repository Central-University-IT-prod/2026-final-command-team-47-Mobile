package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.Influence
import com.prod.prodfinal.domain.model.MatchRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockAdminDataSource @Inject constructor(
    private val mockCardsDataSource: MockCardsDataSource
) {

    private data class CardStatsOverride(val top: Int, val bottom: Int, val left: Int, val right: Int)
    private val cardOverrides = MutableStateFlow<Map<String, CardStatsOverride>>(emptyMap())

    private val matchRules = MutableStateFlow(
        listOf(
            MatchRule("rule_1", "Стандартные правила", "Классические правила Triple Triad", true),
            MatchRule("rule_2", "Случайные правила", "Случайный выбор правил", false),
            MatchRule("rule_combo", "Combo Capture Rule", "Захваченные карты атакуют соседей (нестандартно)", false),
            MatchRule("rule_elemental", "Elemental Rule", "На ячейках поля случайная стихия, даёт +1 к значениям при ходе", false)
        )
    )

    val comboCaptureEnabled: Boolean
        get() = matchRules.value.find { it.id == "rule_combo" }?.isEnabled ?: false

    val elementalModeEnabled: Boolean
        get() = matchRules.value.find { it.id == "rule_elemental" }?.isEnabled ?: false

    private val influences = MutableStateFlow(
        listOf(
            Influence("inf_1", "Сила атаки", "Модификатор силы атаки", 1.0f),
            Influence("inf_2", "Защита", "Модификатор защиты", 1.0f)
        )
    )

    fun getCards(): Flow<List<Card>> = combine(
        mockCardsDataSource.getCards(),
        cardOverrides
    ) { cards, overrides ->
        cards.map { card ->
            overrides[card.id]?.let { o ->
                card.copy(top = o.top, bottom = o.bottom, left = o.left, right = o.right)
            } ?: card
        }
    }

    suspend fun updateCard(cardId: String, top: Int, bottom: Int, left: Int, right: Int) {
        cardOverrides.value = cardOverrides.value + (cardId to CardStatsOverride(top, bottom, left, right))
        mockCardsDataSource.overrideCard(cardId, top, bottom, left, right)
    }

    fun getMatchRules() = matchRules.asStateFlow()

    suspend fun updateMatchRule(ruleId: String, isEnabled: Boolean) {
        matchRules.value = matchRules.value.map {
            if (it.id == ruleId) it.copy(isEnabled = isEnabled) else it
        }
    }

    fun getInfluences() = influences.asStateFlow()

    suspend fun updateInfluence(influenceId: String, modifierValue: Float) {
        influences.value = influences.value.map {
            if (it.id == influenceId) it.copy(modifierValue = modifierValue) else it
        }
    }
}
