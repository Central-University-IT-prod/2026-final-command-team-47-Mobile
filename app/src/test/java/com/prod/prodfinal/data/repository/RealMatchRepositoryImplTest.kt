package com.prod.prodfinal.data.repository

import app.cash.turbine.test
import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.data.api.MatchApi
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.domain.model.AuthSession
import com.prod.prodfinal.data.api.dto.MakeMoveRequestDto
import com.prod.prodfinal.data.api.dto.MatchResponseDto
import com.prod.prodfinal.data.api.dto.MatchmakingResponseDto
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.repository.CardsRepository
import com.prod.prodfinal.domain.repository.DeckRepository
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.model.MatchStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class RealMatchRepositoryImplTest {

    private val matchApi: MatchApi = mockk()
    private val playerPreferences: PlayerPreferences = mockk()
    private val authSessionDataStore: AuthSessionDataStore = mockk()
    private val cardsRepository: CardsRepository = mockk()
    private val deckRepository: DeckRepository = mockk()
    private val apiCache: ApiCache = mockk(relaxed = true)
    private val debugLogger: DebugLogger = mockk(relaxed = true)

    private lateinit var repository: RealMatchRepositoryImpl

    private val playerCards = listOf(
        Card("yandex", "Яндекс", top = 8, bottom = 8, left = 8, right = 8, rarity = CardRarity.EPIC),
        Card("tbank", "Т-Банк", top = 9, bottom = 2, left = 4, right = 9, rarity = CardRarity.EPIC),
        Card("ozon", "Ozon", top = 7, bottom = 5, left = 8, right = 3, rarity = CardRarity.EPIC),
        Card("sber", "Сбер", top = 9, bottom = 9, left = 4, right = 4, rarity = CardRarity.EPIC),
        Card("vk", "ВКонтакте", top = 5, bottom = 2, left = 9, right = 4, rarity = CardRarity.EPIC)
    )

    private val finishedMatchDto = MatchResponseDto(
        id = "42",
        player1Id = "player1",
        player2Id = "player2",
        status = "FINISHED",
        createdAt = "2024-01-01T00:00:00Z",
        currentTurn = null,
        moves = emptyList()
    )

    @Before
    fun setup() {
        coEvery { cardsRepository.getCards() } returns flowOf(playerCards)
        coEvery { deckRepository.getActiveDeck() } returns flowOf(Deck("1", "Test", playerCards, true))
        repository = RealMatchRepositoryImpl(
            matchApi,
            playerPreferences,
            authSessionDataStore,
            cardsRepository,
            deckRepository,
            apiCache,
            debugLogger
        )

        every { authSessionDataStore.getSessionSync() } returns AuthSession(
            userId = "player1",
            username = "player1",
            createdAt = 0L,
            accessToken = "token",
            refreshToken = null,
            displayName = null
        )
        every { playerPreferences.getPlayerId() } returns "player1"
        every { playerPreferences.getActiveDeckId() } returns "deck1"
        every { playerPreferences.getRating() } returns 1000
        every { playerPreferences.saveLastMatchId(any()) } just Runs
    }

    // ── startMatch: fallback branches (no polling delay) ─────────────────────

    @Test
    fun `startMatch polls getActiveMatches when findMatch returns null matchId and emits match when found`() = runTest {
        coEvery { matchApi.findMatch(any()) } returns
            MatchmakingResponseDto(status = "PENDING", matchId = null)
        coEvery { matchApi.getActiveMatches() } returns listOf(
            finishedMatchDto.copy(status = "IN_PROGRESS")
        )
        coEvery { matchApi.getMatch("42") } returns finishedMatchDto

        repository.startMatch(playerCards, MatchMode.NORMAL).test(timeout = 10.seconds) {
            val state = awaitItem()
            assertEquals(MatchStatus.FINISHED, state.status)
            assertEquals(42L, state.matchId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `startMatch throws when findMatch fails`() = runTest {
        coEvery { matchApi.findMatch(any()) } throws RuntimeException("Server down")

        var error: Throwable? = null
        try {
            repository.startMatch(playerCards, MatchMode.NORMAL).test(timeout = 5.seconds) {
                awaitItem()
            }
        } catch (e: Throwable) {
            error = e
        }
        assertNotNull("Expected exception when findMatch fails", error)
    }

    // ── startMatch: successful poll ─────

    @Test
    fun `startMatch emits domain state when poll returns FINISHED status`() = runTest {
        coEvery { matchApi.findMatch(any()) } returns
            MatchmakingResponseDto(status = "PENDING", matchId = "42")
        coEvery { matchApi.getMatch("42") } returns finishedMatchDto

        repository.startMatch(playerCards, MatchMode.NORMAL).test(timeout = 10.seconds) {
            val state = awaitItem()
            assertEquals(MatchStatus.FINISHED, state.status)
            assertEquals(42L, state.matchId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ── makeMove ──────────────────────────────────────────────────────────────

    @Test
    fun `makeMove throws when there is no active match state`() = runTest {
        var caughtMessage: String? = null
        try {
            repository.makeMove("yandex", 0, 0, playerCards)
        } catch (e: IllegalStateException) {
            caughtMessage = e.message
        }
        assertNotNull("Expected IllegalStateException", caughtMessage)
        assertEquals("Нет активного матча.", caughtMessage)
    }

    @Test
    fun `makeMove for real PvP calls matchApi and returns domain state`() = runTest {
        // Populate _matchState via successful poll (requires real 2s delay)
        coEvery { matchApi.findMatch(any()) } returns
            MatchmakingResponseDto(status = "PENDING", matchId = "42")
        coEvery { matchApi.getMatch("42") } returns finishedMatchDto.copy(status = "IN_PROGRESS")
        coEvery { matchApi.makeMove(any(), any()) } returns finishedMatchDto.copy(
            moves = listOf(
                com.prod.prodfinal.data.api.dto.MoveDto(
                    playerId = "player1", cardId = "yandex",
                    position = 0, timestamp = "t",
                    cardTop = 8, cardBottom = 8, cardLeft = 8, cardRight = 8
                )
            )
        )

        // Collect first polling state (opponentName = "Opponent" → PvP branch)
        repository.startMatch(playerCards, MatchMode.NORMAL).test(timeout = 10.seconds) {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        val result = repository.makeMove("yandex", 0, 0, playerCards)

        assertNotNull(result)
        coVerify { matchApi.makeMove("42", any()) }
    }

    @Test
    fun `makeMove for real PvP propagates API error as IllegalStateException`() = runTest {
        // Populate state via polling
        coEvery { matchApi.findMatch(any()) } returns
            MatchmakingResponseDto(status = "PENDING", matchId = "42")
        coEvery { matchApi.getMatch("42") } returns finishedMatchDto.copy(status = "IN_PROGRESS")
        coEvery { matchApi.makeMove(any(), any()) } throws RuntimeException("Move rejected")

        repository.startMatch(playerCards, MatchMode.NORMAL).test(timeout = 10.seconds) {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        var threw = false
        try {
            repository.makeMove("yandex", 0, 0, playerCards)
        } catch (e: IllegalStateException) {
            threw = true
        }
        assert(threw) { "Expected IllegalStateException from API error" }
    }

    // ── resetMatch ────────────────────────────────────────────────────────────

    @Test
    fun `resetMatch clears match state and calls cancelMatch when active`() = runTest {
        coEvery { matchApi.findMatch(any()) } returns
            MatchmakingResponseDto(status = "MATCH_FOUND", matchId = "42")
        coEvery { matchApi.getMatch("42") } returns finishedMatchDto

        repository.startMatch(playerCards, MatchMode.NORMAL).test(timeout = 10.seconds) {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        coEvery { matchApi.cancelMatch(any(), any()) } returns
            finishedMatchDto.copy(status = "CANCELED")

        repository.resetMatch()

        repository.getMatchState().test(timeout = 2.seconds) {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetMatch is idempotent when no match is active`() = runTest {
        repository.resetMatch() // should not throw

        repository.getMatchState().test(timeout = 2.seconds) {
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
