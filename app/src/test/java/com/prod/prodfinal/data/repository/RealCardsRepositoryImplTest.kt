package com.prod.prodfinal.data.repository

import app.cash.turbine.test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.data.api.CardsCatalogApi
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.catalog.CardResponseDto
import com.prod.prodfinal.data.local.dao.CardDao
import com.prod.prodfinal.data.local.entity.CardEntity
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.CardRarity
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class RealCardsRepositoryImplTest {

    private val cardsCatalogApi: CardsCatalogApi = mockk()
    private val playerApi: PlayerApi = mockk()
    private val cardDao: CardDao = mockk()
    private val apiCache: ApiCache = mockk(relaxed = true)
    private val cardsRefreshTrigger = CardsRefreshTrigger(apiCache)
    private val debugLogger: DebugLogger = mockk(relaxed = true)

    private lateinit var repository: RealCardsRepositoryImpl

    // Two catalog cards; only "yandex" will be "owned" by the player
    private val catalogDto1 = CardResponseDto(
        id = "yandex", name = "Яндекс", rarity = "EPIC",
        topPower = 8, rightPower = 8, bottomPower = 8, leftPower = 8
    )
    private val catalogDto2 = CardResponseDto(
        id = "sber", name = "Сбер", rarity = "RARE",
        topPower = 9, rightPower = 4, bottomPower = 9, leftPower = 4
    )

    private val yandexEntity = CardEntity(
        id = "yandex", name = "Яндекс", rarity = "EPIC",
        top = 8, bottom = 8, left = 8, right = 8, isLocked = false
    )

    @Before
    fun setup() {
        coEvery { cardDao.upsertAll(any()) } just Runs
        repository = RealCardsRepositoryImpl(
            cardsCatalogApi, playerApi, cardDao, cardsRefreshTrigger, apiCache, debugLogger
        )
    }

    // ── getCards: success paths ───────────────────────────────────────────────

    @Test
    fun `getCards marks owned cards as unlocked and others as locked`() = runBlocking {
        coEvery { cardsCatalogApi.getCards(any(), any(), any(), any()) } returns listOf(catalogDto1, catalogDto2)
        coEvery { playerApi.getPlayerCards() } returns listOf(catalogDto1) // owns yandex only

        val cards = repository.getCards().first()
        assertEquals(2, cards.size)
        val yandex = cards.first { it.id == "yandex" }
        val sber   = cards.first { it.id == "sber" }
        assertFalse("Owned card must be unlocked", yandex.isLocked)
        assertTrue("Non-owned card must be locked", sber.isLocked)
    }

    @Test
    fun `getCards locks all cards when player API fails`() = runBlocking {
        coEvery { cardsCatalogApi.getCards(any(), any(), any(), any()) } returns listOf(catalogDto1, catalogDto2)
        coEvery { playerApi.getPlayerCards() } throws java.io.IOException("No network")

        val cards = repository.getCards().first()
        assertTrue("All cards must be locked on player API failure", cards.all { it.isLocked })
    }

    @Test
    fun `getCards returns correct domain values from DTO`() = runBlocking {
        coEvery { cardsCatalogApi.getCards(any(), any(), any(), any()) } returns listOf(catalogDto1)
        coEvery { playerApi.getPlayerCards() } returns listOf(catalogDto1)

        val cards = repository.getCards().first()
        val card = cards.first()
        assertEquals("yandex", card.id)
        assertEquals("Яндекс", card.name)
        assertEquals(CardRarity.EPIC, card.rarity)
        assertEquals(8, card.top)
        assertEquals(8, card.bottom)
    }

    // ── getCards: error fallback paths ────────────────────────────────────────

    @Test
    fun `getCards falls back to Room cache when catalog API returns HTTP error`() = runBlocking {
        coEvery { cardsCatalogApi.getCards(any(), any(), any(), any()) } throws retrofit2.HttpException(
            retrofit2.Response.error<Any>(500, "".toResponseBody(null))
        )
        every { cardDao.getAllCards() } returns flowOf(listOf(yandexEntity))

        val cards = repository.getCards().first()
        assertEquals(1, cards.size)
        assertEquals("yandex", cards.first().id)
    }

    @Test
    fun `getCards falls back to Room cache when catalog API throws IOException`() = runBlocking {
        coEvery { cardsCatalogApi.getCards(any(), any(), any(), any()) } throws java.io.IOException("Timeout")
        every { cardDao.getAllCards() } returns flowOf(listOf(yandexEntity))

        val cards = repository.getCards().first()
        assertEquals(1, cards.size)
        assertEquals("yandex", cards.first().id)
    }

    @Test
    fun `getCards emits nothing when catalog fails and Room cache is empty`() = runBlocking {
        coEvery { cardsCatalogApi.getCards(any(), any(), any(), any()) } throws java.io.IOException("No network")
        every { cardDao.getAllCards() } returns flowOf(emptyList())

        // Flow never emits when catalog fails and Room is empty — first() would hang.
        // Use withTimeoutOrNull: if we get nothing within 2s, result is null (expected).
        val result = withTimeoutOrNull(2.seconds) { repository.getCards().first() }
        assertNull("No emission expected when catalog fails and Room is empty", result)
    }

    // ── getCardById ───────────────────────────────────────────────────────────

    @Test
    fun `getCardById emits card from API on success`() = runTest {
        coEvery { cardsCatalogApi.getCardById("yandex") } returns catalogDto1

        repository.getCardById("yandex").test(timeout = 5.seconds) {
            val card = awaitItem()
            assertEquals("yandex", card.id)
            assertEquals("Яндекс", card.name)
            awaitComplete()
        }
    }

    @Test
    fun `getCardById falls back to Room when API throws`() = runTest {
        coEvery { cardsCatalogApi.getCardById("yandex") } throws java.io.IOException("No network")
        every { cardDao.getAllCards() } returns flowOf(listOf(yandexEntity))

        repository.getCardById("yandex").test(timeout = 5.seconds) {
            val card = awaitItem()
            assertEquals("yandex", card.id)
            awaitComplete()
        }
    }

    @Test
    fun `getCardById emits nothing when API fails and card not in Room`() = runTest {
        coEvery { cardsCatalogApi.getCardById("missing") } throws java.io.IOException("No network")
        every { cardDao.getAllCards() } returns flowOf(emptyList())

        repository.getCardById("missing").test(timeout = 5.seconds) {
            awaitComplete()
        }
    }
}
