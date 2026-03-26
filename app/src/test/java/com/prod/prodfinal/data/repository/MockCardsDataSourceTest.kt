package com.prod.prodfinal.data.repository

import app.cash.turbine.test
import com.prod.prodfinal.data.mock.MockCardsDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MockCardsDataSourceTest {

    private lateinit var dataSource: MockCardsDataSource

    @Before
    fun setup() {
        dataSource = MockCardsDataSource()
    }

    @Test
    fun `getCards emits full mock card list`() = runTest {
        dataSource.getCards().test {
            val cards = awaitItem()
            assertTrue("Should have cards", cards.isNotEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getCardById returns correct card`() = runTest {
        dataSource.getCardById("c1").test {
            val card = awaitItem()
            assertEquals("c1", card.id)
            assertEquals("Тестовая карта 1", card.name)
            awaitComplete()
        }
    }

    @Test
    fun `overrideCard updates stats in getCards flow`() = runTest {
        dataSource.overrideCard("c1", top = 1, bottom = 2, left = 3, right = 4)

        dataSource.getCards().test {
            val cards = awaitItem()
            val c1 = cards.first { it.id == "c1" }
            assertEquals(1, c1.top)
            assertEquals(2, c1.bottom)
            assertEquals(3, c1.left)
            assertEquals(4, c1.right)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `unlockCard makes locked card available`() = runTest {
        val lockedId = "c5"

        dataSource.getCards().test {
            val before = awaitItem()
            assertTrue("Card should start locked", before.first { it.id == lockedId }.isLocked)
            cancelAndIgnoreRemainingEvents()
        }

        dataSource.unlockCard(lockedId)

        dataSource.getCards().test {
            val after = awaitItem()
            assertFalse("Card should be unlocked", after.first { it.id == lockedId }.isLocked)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getCards does not emit null`() = runTest {
        dataSource.getCards().test {
            val cards = awaitItem()
            assertNotNull(cards)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
