package com.prod.prodfinal.domain.model

/**
 * Immutable 3×3 game board.
 *
 * Every mutating operation returns a new [GameBoard] instance — the original is never modified.
 * This makes board snapshots safe to pass across coroutines and simplifies diffing for capture
 * animations (see `MatchViewModel.diffCaptures`).
 */
data class GameBoard(
    val cells: List<List<BoardCell>> = List(3) { List(3) { BoardCell() } }
) {
    fun getCell(row: Int, col: Int): BoardCell = cells[row][col]

    /**
     * Returns a new board with [card] placed at ([row], [col]) owned by [ownerId].
     * Preserves the cell's [BoardCell.element] (elemental mode). Does not enforce game rules.
     */
    fun placeCard(row: Int, col: Int, card: Card, ownerId: Long): GameBoard {
        val newCells = cells.map { it.toMutableList() }.toMutableList()
        val existing = newCells[row][col]
        newCells[row][col] = BoardCell(card = card, ownerId = ownerId, element = existing.element)
        return copy(cells = newCells)
    }

    /**
     * Returns a new board with [element] assigned to the empty cell at ([row], [col]).
     * Used during elemental match setup to scatter elemental cells across the board.
     */
    fun withElement(row: Int, col: Int, element: Element?): GameBoard {
        val newCells = cells.map { it.toMutableList() }.toMutableList()
        newCells[row][col] = newCells[row][col].copy(element = element)
        return copy(cells = newCells)
    }

    /**
     * Returns a new board where ([row], [col]) ownership is transferred to [newOwnerId].
     * The card stays in place; only [BoardCell.ownerId] changes.
     */
    fun captureCell(row: Int, col: Int, newOwnerId: Long): GameBoard {
        val newCells = cells.map { it.toMutableList() }.toMutableList()
        val cell = newCells[row][col]
        newCells[row][col] = cell.copy(ownerId = newOwnerId)
        return copy(cells = newCells)
    }

    fun isEmpty(row: Int, col: Int): Boolean = cells[row][col].card == null
}
