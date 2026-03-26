package com.prod.prodfinal.data.mock

import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.bot.BotDifficulty
import com.prod.prodfinal.domain.bot.CaptureEngine
import com.prod.prodfinal.domain.bot.FallbackBotPolicy
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.Element
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockMatchDataSource @Inject constructor(
    private val adminDataSource: MockAdminDataSource,
    private val debugLogger: DebugLogger
) : BotMatchDataSource {

    private val enemyCards = listOf(
        Card("enemy_1", "Бот-Яндекс",    top = 5, bottom = 4, left = 3, right = 3, rarity = CardRarity.RARE),
        Card("enemy_2", "Бот-Сбер",       top = 6, bottom = 5, left = 4, right = 4, rarity = CardRarity.RARE),
        Card("enemy_3", "Бот-Озон",       top = 3, bottom = 7, left = 2, right = 5, rarity = CardRarity.EPIC),
        Card("enemy_4", "Бот-ВК",         top = 4, bottom = 5, left = 6, right = 3, rarity = CardRarity.RARE),
        Card("enemy_5", "Бот-МТС",        top = 8, bottom = 5, left = 3, right = 6, rarity = CardRarity.EPIC)
    )

    private val _matchState = MutableStateFlow<MatchState?>(null)

    override fun startMatch(playerHand: List<Card>): Flow<MatchState> {
        val isElemental = adminDataSource.elementalModeEnabled
        val board = if (isElemental) buildElementalBoard() else GameBoard()
        val state = MatchState(
            matchId = System.currentTimeMillis(),
            matchIdRaw = "bot-${System.currentTimeMillis()}",
            board = board,
            currentTurn = 1,
            playerId = 1,
            opponentId = 2,
            opponentName = "BotPlayer",
            playerScore = 0,
            enemyScore = 0,
            status = MatchStatus.IN_PROGRESS,
            playerHand = playerHand.take(5),
            opponentHandSize = 5,
            isElemental = isElemental
        )
        _matchState.value = state
        return _matchState.asStateFlow().filterNotNull()
    }

    private fun buildElementalBoard(): GameBoard {
        val elements = Element.entries.toMutableList()
        elements.shuffle()
        // Scatter up to 5 random elements across the 9 cells (leaving some cells neutral)
        var board = GameBoard()
        val positions = (0..8).shuffled().take(5)
        positions.forEachIndexed { idx, pos ->
            val row = pos / 3
            val col = pos % 3
            board = board.withElement(row, col, elements[idx % elements.size])
        }
        return board
    }

    override fun makeMove(cardId: String, row: Int, col: Int, playerCards: List<Card>): MatchState {
        val current = _matchState.value ?: return createEmptyState()
        val card = playerCards.find { it.id == cardId } ?: return current

        var board = current.board.placeCard(row, col, card, current.playerId)

        val captures = calculateCaptures(board, row, col, card, current.playerId)
        for ((r, c) in captures) {
            board = board.captureCell(r, c, current.playerId)
        }

        val newHand = current.playerHand.filter { it.id != cardId }
        val playerCells = board.cells.flatten().count { it.ownerId == current.playerId }
        val enemyCells = board.cells.flatten().count { it.ownerId != null && it.ownerId != current.playerId }
        val allFilled = board.cells.flatten().all { it.card != null }

        val newState = current.copy(
            board = board,
            playerHand = newHand,
            playerScore = playerCells,
            enemyScore = enemyCells,
            currentTurn = current.playerId,
            status = if (allFilled || newHand.isEmpty()) MatchStatus.FINISHED else MatchStatus.IN_PROGRESS
        )
        _matchState.value = newState
        return newState
    }

    override suspend fun makeBotMove(state: MatchState): MatchState {
        val emptyCells = state.board.cells.flatten().count { it.card == null }
        if (emptyCells == 0) return state

        // Пытаемся использовать оригинальную логику (индексированный выбор карты).
        // При любой ошибке — переходим к FallbackBotPolicy.
        val (enemyCard, targetRow, targetCol) = try {
            val enemyIdx = 5 - (emptyCells + 1) / 2
            check(enemyIdx in enemyCards.indices) { "enemyIdx $enemyIdx out of bounds" }
            val card = enemyCards[enemyIdx]
            val cell = state.board.cells.flatMapIndexed { ri, rowCells ->
                rowCells.mapIndexedNotNull { ci, cell -> if (cell.card == null) Triple(card, ri, ci) else null }
            }.firstOrNull() ?: error("No empty cell found")
            cell
        } catch (e: Exception) {
            debugLogger.log(
                message = "Original bot logic failed (${e::class.simpleName}: ${e.message}), using fallback difficulty=HARD",
                tag = "FallbackBot"
            )
            val result = FallbackBotPolicy.chooseBotMove(
                state = state,
                botHand = enemyCards,
                difficulty = BotDifficulty.HARD,
                rngSeed = state.matchId
            ) ?: return state.also {
                debugLogger.log(message = "FallbackBotPolicy returned null — skipping bot move", tag = "FallbackBot")
            }
            val card = enemyCards.find { it.id == result.cardId }
                ?: enemyCards.firstOrNull()
                ?: return state
            Triple(card, result.cellIndex / 3, result.cellIndex % 3)
        }

        var finalBoard = state.board.placeCard(targetRow, targetCol, enemyCard, state.opponentId)
        val captures = calculateCaptures(finalBoard, targetRow, targetCol, enemyCard, state.opponentId)
        for ((r, c) in captures) {
            finalBoard = finalBoard.captureCell(r, c, state.opponentId)
        }

        val finalPlayerCells = finalBoard.cells.flatten().count { it.ownerId == state.playerId }
        val finalEnemyCells = finalBoard.cells.flatten().count { it.ownerId != null && it.ownerId != state.playerId }
        val allFilled = finalBoard.cells.flatten().all { it.card != null }

        val newState = state.copy(
            board = finalBoard,
            playerScore = finalPlayerCells,
            enemyScore = finalEnemyCells,
            status = if (allFilled) MatchStatus.FINISHED else MatchStatus.IN_PROGRESS
        )
        _matchState.value = newState
        return newState
    }

    fun getMatchState(): Flow<MatchState?> = _matchState.asStateFlow()

    fun resetMatch() {
        _matchState.value = null
    }

    private fun calculateCaptures(
        board: GameBoard,
        row: Int,
        col: Int,
        card: Card,
        playerId: Long
    ): Set<Pair<Int, Int>> {
        // Apply elemental penalty: if card is placed on an elemental cell, all values -1 (per rules)
        val cellElement = board.getCell(row, col).element
        val effectiveCard = if (cellElement != null) card.withBonus(-1) else card
        return if (adminDataSource.comboCaptureEnabled) {
            calculateCapturesCombo(board, effectiveCard, row, col, playerId)
        } else {
            calculateCapturesStandard(board, effectiveCard, row, col, playerId)
        }
    }

    private fun Card.withBonus(bonus: Int) = copy(
        top = (top + bonus).coerceIn(1, 10),
        bottom = (bottom + bonus).coerceIn(1, 10),
        left = (left + bonus).coerceIn(1, 10),
        right = (right + bonus).coerceIn(1, 10)
    )

    private fun calculateCapturesStandard(
        board: GameBoard,
        card: Card,
        row: Int,
        col: Int,
        playerId: Long
    ): Set<Pair<Int, Int>> = CaptureEngine.calculateCaptures(board, row, col, card, playerId)

    private fun calculateCapturesCombo(
        board: GameBoard,
        card: Card,
        row: Int,
        col: Int,
        playerId: Long
    ): Set<Pair<Int, Int>> {
        val captured = mutableSetOf<Pair<Int, Int>>()
        var workingBoard = board
        val queue = ArrayDeque<Triple<Card, Int, Int>>()
        queue.add(Triple(card, row, col))

        while (queue.isNotEmpty()) {
            val (attacker, r, c) = queue.removeFirst()
            val newCaptures = checkAdjacent(workingBoard, attacker, r, c, playerId, captured)
            for ((nr, nc) in newCaptures) {
                val capturedCard = workingBoard.getCell(nr, nc).card ?: continue
                captured.add(nr to nc)
                workingBoard = workingBoard.captureCell(nr, nc, playerId)
                queue.add(Triple(capturedCard, nr, nc))
            }
        }
        return captured
    }

    private fun checkAdjacent(
        board: GameBoard,
        attacker: Card,
        row: Int,
        col: Int,
        playerId: Long,
        alreadyCaptured: Set<Pair<Int, Int>>
    ): List<Pair<Int, Int>> {
        val directions = listOf(
            Triple(-1, 0, { c: Card -> c.top } to { c: Card -> c.bottom }),
            Triple(1, 0, { c: Card -> c.bottom } to { c: Card -> c.top }),
            Triple(0, -1, { c: Card -> c.left } to { c: Card -> c.right }),
            Triple(0, 1, { c: Card -> c.right } to { c: Card -> c.left })
        )
        val result = mutableListOf<Pair<Int, Int>>()
        for ((dr, dc, valuePair) in directions) {
            val nr = row + dr
            val nc = col + dc
            if (nr !in 0..2 || nc !in 0..2) continue
            if (nr to nc in alreadyCaptured) continue
            val neighbor = board.getCell(nr, nc)
            val neighborCard = neighbor.card ?: continue
            if (neighbor.ownerId == playerId) continue
            if (valuePair.first(attacker) > valuePair.second(neighborCard)) {
                result.add(nr to nc)
            }
        }
        return result
    }

    private fun createEmptyState() = MatchState(
        matchId = 0,
        matchIdRaw = "bot-empty",
        board = GameBoard(),
        currentTurn = 1,
        playerId = 1,
        opponentId = 2,
        opponentName = "BotPlayer",
        playerScore = 0,
        enemyScore = 0,
        status = MatchStatus.SEARCHING,
        playerHand = emptyList(),
        opponentHandSize = 0
    )
}
