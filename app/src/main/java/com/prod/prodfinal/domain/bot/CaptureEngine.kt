package com.prod.prodfinal.domain.bot

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.GameBoard

/**
 * Чистая функция захвата карт по правилам Triple Triad (стандартный режим, без комбо).
 *
 * Вынесено сюда, чтобы и FallbackBotPolicy, и MockMatchDataSource могли использовать
 * одну и ту же логику без дублирования.
 */
object CaptureEngine {

    /**
     * Вычисляет, какие соседние карты захватывает [card], размещённая на ([row], [col]).
     * Захват: значение атакующей карты со стороны соседства СТРОГО БОЛЬШЕ значения
     * соседней карты с противоположной стороны. Карты самого [placerId] не захватываются.
     *
     * @return Множество координат захваченных клеток.
     */
    fun calculateCaptures(
        board: GameBoard,
        row: Int,
        col: Int,
        card: Card,
        placerId: Long
    ): Set<Pair<Int, Int>> {
        // Направления: (dr, dc, значение атакующего, значение защитника)
        val directions = listOf(
            Triple(-1, 0, { c: Card -> c.top }    to { c: Card -> c.bottom }),
            Triple(1,  0, { c: Card -> c.bottom } to { c: Card -> c.top }),
            Triple(0, -1, { c: Card -> c.left }   to { c: Card -> c.right }),
            Triple(0,  1, { c: Card -> c.right }  to { c: Card -> c.left })
        )
        val captured = mutableSetOf<Pair<Int, Int>>()
        for ((dr, dc, valuePair) in directions) {
            val nr = row + dr
            val nc = col + dc
            if (nr !in 0..2 || nc !in 0..2) continue
            val neighbor = board.getCell(nr, nc)
            val neighborCard = neighbor.card ?: continue
            // Не захватываем свои карты
            if (neighbor.ownerId == placerId) continue
            if (valuePair.first(card) > valuePair.second(neighborCard)) {
                captured.add(nr to nc)
            }
        }
        return captured
    }

    /**
     * Применяет ход: размещает [card] на ([row], [col]) и фиксирует захваты.
     * Не меняет оригинальную доску — возвращает новый [GameBoard].
     */
    fun applyMove(
        board: GameBoard,
        row: Int,
        col: Int,
        card: Card,
        placerId: Long
    ): GameBoard {
        var newBoard = board.placeCard(row, col, card, placerId)
        val captures = calculateCaptures(newBoard, row, col, card, placerId)
        for ((r, c) in captures) {
            newBoard = newBoard.captureCell(r, c, placerId)
        }
        return newBoard
    }
}
