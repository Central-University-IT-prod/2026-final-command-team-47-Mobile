package com.prod.prodfinal.domain.bot

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import kotlin.random.Random

/**
 * Offline fallback-бот для Triple Triad.
 *
 * Работает полностью синхронно, без внешних зависимостей и сетевых вызовов.
 * Используется как запасной вариант, когда ML/API-бот недоступен.
 *
 * Так как [MatchState] не хранит руку противника (только [MatchState.opponentHandSize]),
 * рука бота передаётся явно через параметр [botHand].
 */
object FallbackBotPolicy {

    // ── Веса для функции оценки позиции (HARD) ────────────────────────────
    private const val W_MATERIAL     = 120f
    private const val W_CORNERS      = 35f
    private const val W_EDGES        = 12f
    private const val W_CENTER       = 8f
    private const val W_MOBILITY     = 6f
    private const val W_VULNERABILITY = -18f

    // Клетки по типу позиции
    private val CORNERS = setOf(0, 2, 6, 8)
    private val EDGES   = setOf(1, 3, 5, 7)
    private const val CENTER = 4

    /**
     * Выбирает лучший ход для бота.
     *
     * @param state      Текущее состояние матча
     * @param botHand    Карты, доступные боту (рука противника)
     * @param difficulty Уровень сложности
     * @param rngSeed    Зерно генератора случайных чисел (для воспроизводимости)
     * @return Выбранный ход или null, если ходов нет (доска заполнена / рука пуста)
     */
    fun chooseBotMove(
        state: MatchState,
        botHand: List<Card>,
        difficulty: BotDifficulty,
        rngSeed: Long? = null
    ): BotMoveResult? {
        val emptyCells = getEmptyCellIndices(state.board)
        if (emptyCells.isEmpty() || botHand.isEmpty()) return null

        return when (difficulty) {
            BotDifficulty.EASY   -> chooseEasy(state, botHand, emptyCells, rngSeed)
            BotDifficulty.MEDIUM -> chooseMedium(state, botHand, emptyCells)
            BotDifficulty.HARD   -> chooseHard(state, botHand, emptyCells, rngSeed)
        }
    }

    // ── EASY — случайный валидный ход ─────────────────────────────────────

    /**
     * Строит список всех валидных ходов, детерминированно сортирует его
     * (cardId + cellIndex) для воспроизводимости, затем выбирает случайный
     * с помощью сеяного RNG. Tie-break: min cellIndex → min cardId.
     */
    private fun chooseEasy(
        state: MatchState,
        botHand: List<Card>,
        emptyCells: List<Int>,
        rngSeed: Long?
    ): BotMoveResult {
        val moves = buildAllMoves(botHand, emptyCells)
            .sortedWith(compareBy({ it.cardId }, { it.cellIndex }))
        val rng = Random(rngSeed ?: System.currentTimeMillis())
        val chosen = moves[rng.nextInt(moves.size)]
        return chosen.copy(debugReason = "EASY: random (seed=$rngSeed)")
    }

    // ── MEDIUM — жадный 1-ply ────────────────────────────────────────────

    /**
     * Оценивает каждый возможный ход бота по формуле:
     *   score = 100 * flipsNow + 20 * materialDelta + positionalBonus
     *
     * Tie-break: max flipsNow → min cellIndex → min cardId.
     */
    private fun chooseMedium(
        state: MatchState,
        botHand: List<Card>,
        emptyCells: List<Int>
    ): BotMoveResult {
        data class Candidate(
            val move: BotMoveResult,
            val score: Int,
            val flipsNow: Int
        )

        val botId    = state.opponentId
        val playerId = state.playerId

        val candidates = botHand.flatMap { card ->
            emptyCells.map { idx ->
                val row = idx / 3
                val col = idx % 3
                val boardAfter = CaptureEngine.applyMove(state.board, row, col, card, botId)

                val flipsNow = countFlips(state.board, boardAfter, botId)
                val materialDelta = countOwned(boardAfter, botId) - countOwned(boardAfter, playerId)
                val positionalBonus = positionalBonus(idx)
                val score = 100 * flipsNow + 20 * materialDelta + positionalBonus

                Candidate(
                    move = BotMoveResult(card.id, idx, "MEDIUM: score=$score flip=$flipsNow"),
                    score = score,
                    flipsNow = flipsNow
                )
            }
        }

        // Tie-break: max score → max flipsNow → min cellIndex → min cardId
        val best = candidates.maxWithOrNull(
            compareBy(
                { it.score },
                { it.flipsNow },
                { -it.move.cellIndex },
                { -it.move.cardId.compareTo(candidates.first().move.cardId) }
            )
        )!!

        // Среди кандидатов с таким же score — min cellIndex → min cardId
        val topScore = best.score
        val topFlips = best.flipsNow
        return candidates
            .filter { it.score == topScore && it.flipsNow == topFlips }
            .minWith(compareBy({ it.move.cellIndex }, { it.move.cardId }))!!
            .move
    }

    // ── HARD — minimax 2-ply ─────────────────────────────────────────────

    /**
     * Minimax 2-ply: бот → игрок → evaluate.
     * Для каждого хода бота симулируем ход, затем берём worst-case по ходам игрока.
     * Выбираем ход бота с максимальным worst-case score.
     *
     * Tie-break: max worstCase → max flipsNow → min cellIndex → min cardId → rng.
     */
    private fun chooseHard(
        state: MatchState,
        botHand: List<Card>,
        emptyCells: List<Int>,
        rngSeed: Long?
    ): BotMoveResult {
        val botId    = state.opponentId
        val playerId = state.playerId

        data class Candidate(
            val move: BotMoveResult,
            val worstCase: Float,
            val flipsNow: Int
        )

        val candidates = botHand.flatMap { card ->
            emptyCells.map { idx ->
                val row = idx / 3
                val col = idx % 3
                val boardAfter = CaptureEngine.applyMove(state.board, row, col, card, botId)
                val flipsNow   = countFlips(state.board, boardAfter, botId)

                // Оставшиеся пустые клетки после хода бота
                val remainingEmpty = getEmptyCellIndices(boardAfter)

                // Worst-case: минимальная оценка по всем ответным ходам игрока
                val worstCase: Float = if (remainingEmpty.isEmpty() || state.playerHand.isEmpty()) {
                    // Если ходов нет — сразу оцениваем позицию
                    evaluate(boardAfter, botId, playerId)
                } else {
                    state.playerHand.flatMap { playerCard ->
                        remainingEmpty.map { pIdx ->
                            val pRow = pIdx / 3
                            val pCol = pIdx % 3
                            val boardFinal = CaptureEngine.applyMove(boardAfter, pRow, pCol, playerCard, playerId)
                            evaluate(boardFinal, botId, playerId)
                        }
                    }.minOrNull() ?: evaluate(boardAfter, botId, playerId)
                }

                Candidate(
                    move = BotMoveResult(card.id, idx, "HARD: worst=$worstCase flip=$flipsNow"),
                    worstCase = worstCase,
                    flipsNow = flipsNow
                )
            }
        }

        // Tie-break: max worstCase → max flipsNow → min cellIndex → min cardId → rng
        val maxWorst = candidates.maxOf { it.worstCase }
        val maxFlips = candidates.filter { it.worstCase == maxWorst }.maxOf { it.flipsNow }

        val tied = candidates
            .filter { it.worstCase == maxWorst && it.flipsNow == maxFlips }
            .sortedWith(compareBy({ it.move.cellIndex }, { it.move.cardId }))

        // Если после сортировки ещё остаётся ничья — берём первый (rng не меняет порядок, т.к. сортировка детерминирована)
        val rng = Random(rngSeed ?: System.currentTimeMillis())
        return tied[rng.nextInt(tied.size)].move
    }

    // ── Функция оценки позиции ────────────────────────────────────────────

    /**
     * Эвристическая оценка доски с точки зрения бота.
     * Положительное значение = лучше для бота.
     */
    private fun evaluate(board: GameBoard, botId: Long, playerId: Long): Float {
        val cells = board.cells.flatten()

        val botCards    = cells.count { it.ownerId == botId }.toFloat()
        val playerCards = cells.count { it.ownerId == playerId }.toFloat()

        // Контроль позиционно важных клеток: (кол-во под ботом) - (кол-во под игроком)
        val cornerControl = CORNERS.sumOf { idx ->
            val cell = cells[idx]
            when (cell.ownerId) { botId -> 1; playerId -> -1; else -> 0 }
        }.toFloat()

        val edgeControl = EDGES.sumOf { idx ->
            val cell = cells[idx]
            when (cell.ownerId) { botId -> 1; playerId -> -1; else -> 0 }
        }.toFloat()

        val centerControl = cells[CENTER].let {
            when (it.ownerId) { botId -> 1f; playerId -> -1f; else -> 0f }
        }

        // Мобильность: (пустые клетки × разница в размере рук) — упрощённо через количество пустых клеток
        val emptyCount = cells.count { it.card == null }.toFloat()
        // Если пустых клеток нет — мобильность нулевая
        val mobilityDelta = if (emptyCount > 0f) (botCards - playerCards) / emptyCount else 0f

        // Уязвимость: карта бота уязвима, если рядом с ней есть пустая клетка
        // (упрощённая эвристика без анализа конкретной руки игрока)
        val vulnerable = (0..8).count { idx ->
            val cell = cells[idx]
            if (cell.ownerId != botId || cell.card == null) return@count false
            val row = idx / 3
            val col = idx % 3
            // Хотя бы одна соседняя клетка пустая
            listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1).any { (dr, dc) ->
                val nr = row + dr; val nc = col + dc
                nr in 0..2 && nc in 0..2 && board.getCell(nr, nc).card == null
            }
        }.toFloat()

        return (botCards - playerCards) * W_MATERIAL +
            cornerControl * W_CORNERS +
            edgeControl   * W_EDGES +
            centerControl * W_CENTER +
            mobilityDelta * W_MOBILITY +
            vulnerable    * W_VULNERABILITY
    }

    // ── Вспомогательные функции ───────────────────────────────────────────

    /** Индексы пустых клеток доски (row-major: row = idx/3, col = idx%3). */
    internal fun getEmptyCellIndices(board: GameBoard): List<Int> =
        (0..8).filter { idx -> board.isEmpty(idx / 3, idx % 3) }

    /** Количество карт на доске, принадлежащих [ownerId]. */
    private fun countOwned(board: GameBoard, ownerId: Long): Int =
        board.cells.flatten().count { it.ownerId == ownerId }

    /**
     * Считает, сколько клеток перешло в собственность [newOwnerId] между
     * старой и новой доской (захваты, совершённые последним ходом).
     */
    private fun countFlips(oldBoard: GameBoard, newBoard: GameBoard, newOwnerId: Long): Int {
        var flips = 0
        for (r in 0..2) {
            for (c in 0..2) {
                val old = oldBoard.getCell(r, c)
                val new = newBoard.getCell(r, c)
                // Клетка уже имела карту → владелец сменился на нашего
                if (old.card != null && old.ownerId != newOwnerId && new.ownerId == newOwnerId) {
                    flips++
                }
            }
        }
        return flips
    }

    /** Позиционный бонус для клетки по индексу. */
    private fun positionalBonus(cellIndex: Int): Int = when (cellIndex) {
        in CORNERS -> 3
        CENTER     -> 2
        in EDGES   -> 1
        else       -> 0
    }

    /** Генерирует все возможные ходы из комбинации [botHand] × [emptyCells]. */
    private fun buildAllMoves(botHand: List<Card>, emptyCells: List<Int>): List<BotMoveResult> =
        botHand.flatMap { card ->
            emptyCells.map { idx -> BotMoveResult(card.id, idx, "") }
        }

    // ── Маппинг сложности ─────────────────────────────────────────────────

    /**
     * Определяет уровень сложности по [com.prod.prodfinal.domain.model.MatchMode].
     * VS_BOT → HARD, остальные режимы → MEDIUM.
     */
    fun mapDifficulty(modeApiValue: String): BotDifficulty = when (modeApiValue) {
        "vs_bot" -> BotDifficulty.HARD
        else     -> BotDifficulty.MEDIUM
    }
}
