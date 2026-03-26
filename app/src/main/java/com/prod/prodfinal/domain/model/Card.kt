package com.prod.prodfinal.domain.model

/**
 * Represents a single game card.
 *
 * Each side value (1–10) is compared against the opposing side of an adjacent card to determine
 * capture: a card is captured when the placed card's value on the touching side is strictly
 * greater than the neighbour's value on the opposite side.
 *
 * @property top    Value on the top edge (1–10).
 * @property bottom Value on the bottom edge (1–10).
 * @property left   Value on the left edge (1–10).
 * @property right  Value on the right edge (1–10).
 * @property isLocked True when the player does not own this card; locked cards appear in the
 *                    catalog but cannot be added to a deck.
 */
data class Card(
    val id: String,
    val name: String,
    val top: Int,
    val bottom: Int,
    val left: Int,
    val right: Int,
    val rarity: CardRarity,
    val isLocked: Boolean = false,
    val artworkUrl: String? = null
)

/**
 * Drop-rate tier of a card. Affects visual presentation and (future) pack-opening probabilities.
 */
enum class CardRarity(val displayName: String, val filterDisplayName: String) {
    COMMON("Обычная", "Обычные"),
    RARE("Редкая", "Редкие"),
    EPIC("Эпическая", "Эпические"),
    LEGENDARY("Легендарная", "Легендарные")
}
