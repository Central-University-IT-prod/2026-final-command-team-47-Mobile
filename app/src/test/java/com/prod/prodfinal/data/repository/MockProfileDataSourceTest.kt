package com.prod.prodfinal.data.repository

import app.cash.turbine.test
import com.prod.prodfinal.data.mock.MockProfileDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MockProfileDataSourceTest {

    private lateinit var dataSource: MockProfileDataSource

    @Before
    fun setup() {
        dataSource = MockProfileDataSource()
    }

    @Test
    fun `getProfile emits default mock player`() = runTest {
        dataSource.getProfile().test {
            val player = awaitItem()
            assertEquals("CardMaster", player.username)
            assertEquals(1250, player.rating)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updateAfterMatch increments wins and rating on positive change`() = runTest {
        dataSource.updateAfterMatch(ratingChange = 50, coinsReward = 100)

        dataSource.getProfile().test {
            val player = awaitItem()
            assertEquals(1300, player.rating)
            assertEquals(29, player.wins)
            assertEquals(1600, player.coins)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `updateAfterMatch increments losses and decrements rating on negative change`() = runTest {
        dataSource.updateAfterMatch(ratingChange = -30, coinsReward = 20)

        dataSource.getProfile().test {
            val player = awaitItem()
            assertEquals(1220, player.rating)
            assertEquals(15, player.losses)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `rating cannot go below zero`() = runTest {
        dataSource.updateAfterMatch(ratingChange = -9999, coinsReward = 0)

        dataSource.getProfile().test {
            val player = awaitItem()
            assertTrue("Rating must not be negative", player.rating >= 0)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
