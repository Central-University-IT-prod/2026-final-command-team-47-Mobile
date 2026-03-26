package com.prod.prodfinal.feature.match

import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.domain.usecase.CancelMatchmakingUseCase
import com.prod.prodfinal.domain.usecase.GetDeckUseCase
import com.prod.prodfinal.domain.usecase.GetDecksUseCase
import com.prod.prodfinal.domain.usecase.SetActiveDeckUseCase
import com.prod.prodfinal.domain.usecase.StartMatchUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchHomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getDecksUseCase: GetDecksUseCase
    private lateinit var getDeckUseCase: GetDeckUseCase
    private lateinit var setActiveDeckUseCase: SetActiveDeckUseCase
    private lateinit var startMatchUseCase: StartMatchUseCase
    private lateinit var cancelMatchmakingUseCase: CancelMatchmakingUseCase
    private lateinit var playerPreferences: PlayerPreferences
    private lateinit var debugLogger: DebugLogger
    private lateinit var viewModel: MatchHomeViewModel

    private val cards = listOf(
        Card("c1", "Card1", 5, 5, 5, 5, CardRarity.COMMON),
        Card("c2", "Card2", 6, 4, 6, 4, CardRarity.RARE),
        Card("c3", "Card3", 4, 6, 4, 6, CardRarity.COMMON),
        Card("c4", "Card4", 7, 3, 7, 3, CardRarity.RARE),
        Card("c5", "Card5", 3, 7, 3, 7, CardRarity.COMMON)
    )
    private val activeDeck = Deck("deck-1", "Main", cards, isActive = true)
    private val emptyDeck = Deck("deck-1", "Empty", emptyList(), isActive = true)
    private val incompleteDeck = Deck("deck-1", "Incomplete", cards.take(3), isActive = true)

    private val mockMatchState = MatchState(
        matchId = 1L, matchIdRaw = "m1", board = GameBoard(),
        currentTurn = 1L, playerId = 1L, opponentId = 2L, opponentName = "Opponent",
        playerScore = 0, enemyScore = 0, status = MatchStatus.IN_PROGRESS,
        playerHand = cards, opponentHandSize = 5
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getDecksUseCase = mockk()
        getDeckUseCase = mockk()
        setActiveDeckUseCase = mockk()
        startMatchUseCase = mockk()
        cancelMatchmakingUseCase = mockk(relaxed = true)
        playerPreferences = mockk()
        debugLogger = mockk(relaxed = true)

        every { getDecksUseCase() } returns flowOf(listOf(activeDeck))
        every { getDeckUseCase.getActiveDeck() } returns flowOf(activeDeck)
        every { playerPreferences.getMatchMode() } returns "normal"
        every { playerPreferences.saveMatchMode(any()) } just Runs
        coEvery { startMatchUseCase(any(), any()) } returns flowOf(mockMatchState)
        coEvery { cancelMatchmakingUseCase() } just Runs
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel() = MatchHomeViewModel(
        getDecksUseCase, getDeckUseCase, setActiveDeckUseCase,
        startMatchUseCase, cancelMatchmakingUseCase, playerPreferences, debugLogger
    )

    @Test
    fun `initial searchState is Idle`() {
        val vm = buildViewModel()
        assertEquals(MatchSearchState.Idle, vm.searchState.value)
    }

    @Test
    fun `findOpponent transitions to MatchFound on successful startMatch`() = runTest {
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        advanceUntilIdle()
        assertEquals(MatchSearchState.MatchFound, vm.searchState.value)
    }

    @Test
    fun `findOpponent does not start search when deck has less than 5 cards`() = runTest {
        every { getDeckUseCase.getActiveDeck() } returns flowOf(emptyDeck)
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        advanceUntilIdle()
        assertEquals(MatchSearchState.Idle, vm.searchState.value)
    }

    @Test
    fun `findOpponent does not start search when deck has 3 cards`() = runTest {
        every { getDeckUseCase.getActiveDeck() } returns flowOf(incompleteDeck)
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        advanceUntilIdle()
        assertEquals(MatchSearchState.Idle, vm.searchState.value)
    }

    @Test
    fun `findOpponent transitions to Error on startMatchUseCase exception`() = runTest {
        coEvery { startMatchUseCase(any(), any()) } throws RuntimeException("Server down")
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        advanceUntilIdle()
        assertTrue(vm.searchState.value is MatchSearchState.Error)
    }

    @Test
    fun `cancelSearch resets searchState to Idle`() = runTest {
        coEvery { startMatchUseCase(any(), any()) } returns kotlinx.coroutines.flow.flow {
            kotlinx.coroutines.delay(10_000)
        }
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        testDispatcher.scheduler.advanceTimeBy(100)
        vm.cancelSearch()
        advanceUntilIdle()
        assertEquals(MatchSearchState.Idle, vm.searchState.value)
    }

    @Test
    fun `findOpponent is a no-op when already searching`() = runTest {
        coEvery { startMatchUseCase(any(), any()) } returns kotlinx.coroutines.flow.flow {
            kotlinx.coroutines.delay(10_000)
        }
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        testDispatcher.scheduler.advanceTimeBy(100)
        val stateBeforeSecondCall = vm.searchState.value
        vm.findOpponent() // should be ignored
        testDispatcher.scheduler.advanceTimeBy(100)
        assertEquals(stateBeforeSecondCall, vm.searchState.value)
        vm.cancelSearch()
    }

    @Test
    fun `resetSearchState sets state to Idle`() = runTest {
        coEvery { startMatchUseCase(any(), any()) } returns flowOf(mockMatchState)
        val vm = buildViewModel()
        advanceUntilIdle()
        vm.findOpponent()
        advanceUntilIdle()
        assertEquals(MatchSearchState.MatchFound, vm.searchState.value)
        vm.resetSearchState()
        assertEquals(MatchSearchState.Idle, vm.searchState.value)
    }

    @Test
    fun `uiState loads decks on init`() = runTest {
        val vm = buildViewModel()
        advanceUntilIdle()
        assertEquals(activeDeck, vm.uiState.value.activeDeck)
        assertTrue(vm.uiState.value.decks.isNotEmpty())
    }
}
