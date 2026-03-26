package com.prod.prodfinal.data.repository

import app.cash.turbine.test
import com.prod.prodfinal.data.mock.MockAdminDataSource
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.data.mock.MockMatchDataSource
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.MatchStatus
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class MatchDataSourceIntegrationTest {

    private lateinit var adminDataSource: MockAdminDataSource
    private lateinit var dataSource: MockMatchDataSource
    private lateinit var debugLogger: DebugLogger

    private val testCards = listOf(
        Card("yandex", "Яндекс", top = 8, bottom = 8, left = 8, right = 8, rarity = CardRarity.EPIC),
        Card("tbank", "Т-Банк", top = 9, bottom = 2, left = 4, right = 9, rarity = CardRarity.EPIC),
        Card("ozon", "Ozon", top = 7, bottom = 5, left = 8, right = 3, rarity = CardRarity.EPIC),
        Card("sber", "Сбер", top = 9, bottom = 9, left = 4, right = 4, rarity = CardRarity.EPIC),
        Card("vk", "ВКонтакте", top = 5, bottom = 2, left = 9, right = 4, rarity = CardRarity.EPIC)
    )

    @Before
    fun setup() {
        adminDataSource = mockk(relaxed = true)
        debugLogger = mockk(relaxed = true)
        every { adminDataSource.comboCaptureEnabled } returns false
        dataSource = MockMatchDataSource(adminDataSource, debugLogger)
    }

    @Test
    fun `startMatch emits state with IN_PROGRESS status`() = runTest {
        dataSource.startMatch(testCards).test {
            val state = awaitItem()
            assertEquals(MatchStatus.IN_PROGRESS, state.status)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startMatch sets correct player and opponent ids`() = runTest {
        dataSource.startMatch(testCards).test {
            val state = awaitItem()
            assertEquals(1L, state.playerId)
            assertEquals(2L, state.opponentId)
            assertEquals("BotPlayer", state.opponentName)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startMatch populates player hand`() = runTest {
        dataSource.startMatch(testCards).test {
            val state = awaitItem()
            assertEquals(5, state.playerHand.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `makeMove places card on board and removes from hand`() = runTest {
        dataSource.startMatch(testCards).test { awaitItem(); cancelAndIgnoreRemainingEvents() }

        val result = dataSource.makeMove("yandex", 0, 0, testCards)
        assertNotNull(result)
        assertEquals(4, result.playerHand.size)
        assertNotNull("Card should be placed at (0,0)", result.board.cells[0][0].card)
    }

    @Test
    fun `getMatchState returns null before match starts`() = runTest {
        // A fresh data source has no match
        val fresh = MockMatchDataSource(adminDataSource, debugLogger)
        fresh.getMatchState().test {
            val state = awaitItem()
            assertNull(state)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetMatch clears match state`() = runTest {
        dataSource.startMatch(testCards).test { awaitItem(); cancelAndIgnoreRemainingEvents() }
        dataSource.resetMatch()

        dataSource.getMatchState().test {
            val state = awaitItem()
            assertNull(state)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
