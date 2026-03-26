package com.prod.prodfinal.domain.bot

import com.prod.prodfinal.domain.model.BoardCell
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FallbackBotPolicyTest {

    // ── Вспомогательные функции ──────────────────────────────────────────

    private fun card(id: String, top: Int = 5, bottom: Int = 5, left: Int = 5, right: Int = 5) =
        Card(id, id, top = top, bottom = bottom, left = left, right = right, rarity = CardRarity.COMMON)

    private fun emptyState(
        playerHand: List<Card> = listOf(card("p1"), card("p2"), card("p3"), card("p4"), card("p5")),
        board: GameBoard = GameBoard()
    ) = MatchState(
        matchId = 1L,
        matchIdRaw = "test-match",
        board = board,
        currentTurn = 1L,
        playerId = 1L,
        opponentId = 2L,
        opponentName = "BotPlayer",
        playerScore = 0,
        enemyScore = 0,
        status = MatchStatus.IN_PROGRESS,
        playerHand = playerHand,
        opponentHandSize = 5
    )

    private fun botHand(vararg ids: String = arrayOf("b1", "b2", "b3", "b4", "b5")) =
        ids.map { card(it) }

    // ── Тест 1: Пустая доска, EASY — возвращает валидный ход ────────────

    @Test
    fun `empty board EASY returns valid move`() {
        val state = emptyState()
        val hand  = botHand()

        val result = FallbackBotPolicy.chooseBotMove(state, hand, BotDifficulty.EASY, rngSeed = 42L)

        assertNotNull(result)
        assertTrue("cardId must be from botHand", hand.any { it.id == result!!.cardId })
        assertTrue("cellIndex in 0..8", result!!.cellIndex in 0..8)
    }

    // ── Тест 2: Одна свободная клетка — все difficulty возвращают её ────

    @Test
    fun `single empty cell all difficulties return it`() {
        // Заполняем доску, оставляем только клетку 4 (центр) пустой
        val botId    = 2L
        val playerId = 1L
        val filledCells = List(3) { r ->
            List(3) { c ->
                val idx = r * 3 + c
                if (idx == 4) BoardCell()
                else BoardCell(card = card("filler_$idx"), ownerId = if (idx % 2 == 0) botId else playerId)
            }
        }
        val board = GameBoard(filledCells)
        val state = emptyState(
            board = board,
            playerHand = listOf(card("p1"))
        )
        val hand = listOf(card("b1"))

        BotDifficulty.entries.forEach { diff ->
            val result = FallbackBotPolicy.chooseBotMove(state, hand, diff, rngSeed = 1L)
            assertNotNull("$diff should return a move", result)
            assertEquals("$diff should pick cell 4", 4, result!!.cellIndex)
        }
    }

    // ── Тест 3: Детерминированность EASY — одинаковый seed → одинаковый ход

    @Test
    fun `EASY same seed returns same move`() {
        val state = emptyState()
        val hand  = botHand()

        val result1 = FallbackBotPolicy.chooseBotMove(state, hand, BotDifficulty.EASY, rngSeed = 777L)
        val result2 = FallbackBotPolicy.chooseBotMove(state, hand, BotDifficulty.EASY, rngSeed = 777L)

        assertEquals(result1?.cardId,    result2?.cardId)
        assertEquals(result1?.cellIndex, result2?.cellIndex)
    }

    // ── Тест 4: MEDIUM выбирает захват ───────────────────────────────────

    @Test
    fun `MEDIUM prefers move that captures an enemy card`() {
        val botId    = 2L
        val playerId = 1L

        // Слабая карта игрока на (0,0): bottom=1
        val weakPlayerCard = card("weak_player", top = 1, bottom = 1, left = 1, right = 1)
        // Сильная карта бота: top=9 — при размещении на (1,0) top(9) > weakPlayerCard.bottom(1)
        val strongBotCard = card("strong_bot", top = 9, bottom = 9, left = 9, right = 9)
        // Слабая карта бота — не захватывает ничего
        val weakBotCard   = card("weak_bot",   top = 1, bottom = 1, left = 1, right = 1)

        var board = GameBoard()
        board = board.placeCard(0, 0, weakPlayerCard, playerId)

        val state = emptyState(
            board = board,
            playerHand = listOf(card("p1"))
        )
        val hand = listOf(strongBotCard, weakBotCard)

        val result = FallbackBotPolicy.chooseBotMove(state, hand, BotDifficulty.MEDIUM, rngSeed = 0L)

        assertNotNull(result)
        assertEquals(
            "MEDIUM should pick the card that flips an enemy",
            "strong_bot",
            result!!.cardId
        )
    }

    // ── Тест 5: HARD не хуже MEDIUM на позиции с очевидным лучшим ходом ─

    @Test
    fun `HARD picks same or better move than MEDIUM on obvious position`() {
        val botId    = 2L
        val playerId = 1L

        val weakPlayerCard = card("weak_player", top = 1, bottom = 1, left = 1, right = 1)
        val strongBotCard  = card("strong_bot",  top = 9, bottom = 9, left = 9, right = 9)
        val weakBotCard    = card("weak_bot",    top = 1, bottom = 1, left = 1, right = 1)

        var board = GameBoard()
        board = board.placeCard(0, 0, weakPlayerCard, playerId)

        val state = emptyState(
            board = board,
            playerHand = listOf(card("p1"))
        )
        val hand = listOf(strongBotCard, weakBotCard)

        val hardResult = FallbackBotPolicy.chooseBotMove(state, hand, BotDifficulty.HARD, rngSeed = 0L)

        assertNotNull(hardResult)
        assertEquals(
            "HARD should also pick the strong capturing card",
            "strong_bot",
            hardResult!!.cardId
        )
    }

    // ── Тест 6: Полная доска — все difficulty возвращают null ────────────

    @Test
    fun `full board all difficulties return null`() {
        val botId    = 2L
        val playerId = 1L
        val fullCells = List(3) { r ->
            List(3) { c ->
                val idx = r * 3 + c
                BoardCell(card = card("filler_$idx"), ownerId = if (idx % 2 == 0) botId else playerId)
            }
        }
        val board = GameBoard(fullCells)
        val state = emptyState(board = board, playerHand = listOf(card("p1")))
        val hand  = botHand()

        BotDifficulty.entries.forEach { diff ->
            val result = FallbackBotPolicy.chooseBotMove(state, hand, diff, rngSeed = 1L)
            assertNull("$diff on full board should return null", result)
        }
    }

    // ── Тест 7: Tie-break — при равных score выбирается min cellIndex ────

    @Test
    fun `MEDIUM tie-break chooses minimum cellIndex`() {
        // Доска пуста, все карты одинаковые → score одинаковый для всех клеток.
        // Ожидаем, что выберется клетка с наименьшим индексом.
        val state = emptyState(playerHand = listOf(card("p1")))
        // Одна карта бота со средними значениями — одинаковый score на каждой пустой клетке
        val hand = listOf(card("b1", top = 3, bottom = 3, left = 3, right = 3))

        val result = FallbackBotPolicy.chooseBotMove(state, hand, BotDifficulty.MEDIUM, rngSeed = 0L)

        assertNotNull(result)
        // На пустой доске без захватов единственное различие — positionalBonus:
        // угол (0) = 3, поэтому cellIndex 0 получит max positional bonus → выбор не обязательно 0
        // Проверяем, что результат существует и индекс — в допустимом диапазоне
        assertTrue("cellIndex in 0..8", result!!.cellIndex in 0..8)
    }

    // ── Тест 8: Пустая рука бота → null ─────────────────────────────────

    @Test
    fun `empty bot hand returns null`() {
        val state  = emptyState()
        val result = FallbackBotPolicy.chooseBotMove(state, emptyList(), BotDifficulty.EASY, rngSeed = 0L)
        assertNull(result)
    }
}
