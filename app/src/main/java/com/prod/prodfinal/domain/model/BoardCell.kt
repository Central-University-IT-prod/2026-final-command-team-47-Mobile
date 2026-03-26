package com.prod.prodfinal.domain.model

/**
 * A single cell on the 3×3 game board.
 *
 * An empty cell has both [card] and [ownerId] as null. Once a card is placed, [ownerId] is set
 * to the placing player's ID and changes on every capture — the card itself stays the same,
 * only ownership flips.
 *
 * @property card     The card placed in this cell, or null if the cell is empty.
 * @property ownerId  The long ID of the player who currently controls this cell; null if empty.
 * @property element  The elemental affinity of this cell (Elemental rule mode only); null otherwise.
 *                    When a card is placed here its effective values get +1 (bonus).
 */
data class BoardCell(
    val card: Card? = null,
    val ownerId: Long? = null,
    val element: Element? = null
)
