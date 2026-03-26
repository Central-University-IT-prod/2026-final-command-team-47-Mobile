package com.prod.prodfinal.feature.match

import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.BoardCell
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import com.prod.prodfinal.domain.usecase.GetLastMatchIdUseCase
import com.prod.prodfinal.domain.usecase.MakeBotMoveUseCase
import com.prod.prodfinal.domain.usecase.MakeMoveUseCase
import com.prod.prodfinal.domain.usecase.ObserveMatchStateUseCase
import com.prod.prodfinal.domain.usecase.RefreshMatchStateUseCase
import com.prod.prodfinal.domain.usecase.ResumeMatchUseCase
import com.prod.prodfinal.domain.usecase.ResetMatchUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MatchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var observeMatchStateUseCase: ObserveMatchStateUseCase
    private lateinit var makeMoveUseCase: MakeMoveUseCase
    private lateinit var makeBotMoveUseCase: MakeBotMoveUseCase
    private lateinit var refreshMatchStateUseCase: RefreshMatchStateUseCase
    private lateinit var getLastMatchIdUseCase: GetLastMatchIdUseCase
    private lateinit var resumeMatchUseCase: ResumeMatchUseCase
    private lateinit var resetMatchUseCase: ResetMatchUseCase
    private lateinit var debugLogger: DebugLogger
    private lateinit var viewModel: MatchViewModel

    private val playerCards = listOf(
        Card("c1", "Карта 1", 9, 5, 5, 5, CardRarity.EPIC),
        Card("c2", "Карта 2", 7, 3, 6, 4, CardRarity.RARE),
        Card("c3", "Карта 3", 8, 1, 8, 2, CardRarity.EPIC),
        Card("c4", "Карта 4", 4, 6, 3, 7, CardRarity.COMMON),
        Card("c5", "Карта 5", 6, 2, 7, 3, CardRarity.RARE)
    )

    private val initialMatchState = MatchState(
        matchId = 1L,
        matchIdRaw = "test-1",
        board = GameBoard(),
        currentTurn = 1L,
        playerId = 1L,
        opponentId = 2L,
        opponentName = "BotPlayer",
        playerScore = 5,
        enemyScore = 4,
        status = MatchStatus.IN_PROGRESS,
        playerHand = playerCards,
        opponentHandSize = 5
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        observeMatchStateUseCase = mockk()
        makeMoveUseCase = mockk()
        makeBotMoveUseCase = mockk()
        refreshMatchStateUseCase = mockk()
        getLastMatchIdUseCase = mockk()
        resumeMatchUseCase = mockk()
        resetMatchUseCase = mockk()
        debugLogger = mockk(relaxed = true)

        every { observeMatchStateUseCase() } returns flowOf(initialMatchState)
        every { getLastMatchIdUseCase() } returns null
        coEvery { refreshMatchStateUseCase() } returns null
        coEvery { resetMatchUseCase() } just Runs

        viewModel = MatchViewModel(
            observeMatchStateUseCase,
            makeMoveUseCase,
            makeBotMoveUseCase,
            refreshMatchStateUseCase,
            getLastMatchIdUseCase,
            resumeMatchUseCase,
            resetMatchUseCase,
            debugLogger
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading then transitions to Success`() = runTest {
        advanceUntilIdle()
        val state = viewModel.matchState.value
        assertTrue(state is UiState.Success)
        assertEquals(MatchStatus.IN_PROGRESS, (state as UiState.Success).data.status)
    }

    @Test
    fun `selectCard updates selectedCard state`() = runTest {
        advanceUntilIdle()
        viewModel.selectCard(playerCards[0])
        assertEquals(playerCards[0].id, viewModel.selectedCard.value?.id)
    }

    @Test
    fun `placeCardById clears selectedCard after move`() = runTest {
        val isPlayerTurnJob = launch { viewModel.isPlayerTurn.collect {} }
        advanceUntilIdle()

        val stateAfterMove = initialMatchState.copy(
            board = initialMatchState.board.placeCard(0, 0, playerCards[0], 1L),
            playerHand = playerCards.drop(1)
        )

        coEvery { makeMoveUseCase(any(), any(), any(), any()) } returns stateAfterMove
        coEvery { makeBotMoveUseCase(any()) } returns stateAfterMove

        viewModel.selectCard(playerCards[0])
        viewModel.placeCardById(playerCards[0].id, 0, 0)
        advanceUntilIdle()

        assertEquals(null, viewModel.selectedCard.value)
        isPlayerTurnJob.cancel()
    }

    @Test
    fun `placeCardById does nothing when no match state`() = runTest {
        every { observeMatchStateUseCase() } returns flowOf(null)
        val vmNoMatch = MatchViewModel(
            observeMatchStateUseCase, makeMoveUseCase, makeBotMoveUseCase,
            refreshMatchStateUseCase, getLastMatchIdUseCase, resumeMatchUseCase, resetMatchUseCase, debugLogger
        )
        advanceUntilIdle()

        vmNoMatch.placeCardById(playerCards[0].id, 0, 0)
        advanceUntilIdle()

        assertTrue(vmNoMatch.matchState.value is UiState.Empty)
    }

    @Test
    fun `FINISHED match status is reflected in match state`() = runTest {
        val finishedState = initialMatchState.copy(status = MatchStatus.FINISHED, playerScore = 9, enemyScore = 0)
        every { observeMatchStateUseCase() } returns flowOf(finishedState)

        val vmFinished = MatchViewModel(
            observeMatchStateUseCase, makeMoveUseCase, makeBotMoveUseCase,
            refreshMatchStateUseCase, getLastMatchIdUseCase, resumeMatchUseCase, resetMatchUseCase, debugLogger
        )
        advanceUntilIdle()

        val state = vmFinished.matchState.value
        assertTrue(state is UiState.Success)
        assertEquals(MatchStatus.FINISHED, (state as UiState.Success).data.status)
    }

    @Test
    fun `placeCardById ignores move on occupied cell`() = runTest {
        advanceUntilIdle()

        val boardWithCard = initialMatchState.board.placeCard(0, 0, playerCards[1], 2L)
        val occupiedState = initialMatchState.copy(board = boardWithCard)
        every { observeMatchStateUseCase() } returns flowOf(occupiedState)

        val vm = MatchViewModel(
            observeMatchStateUseCase, makeMoveUseCase, makeBotMoveUseCase,
            refreshMatchStateUseCase, getLastMatchIdUseCase, resumeMatchUseCase, resetMatchUseCase, debugLogger
        )
        advanceUntilIdle()

        vm.placeCardById(playerCards[0].id, 0, 0)
        advanceUntilIdle()

        assertFalse(vm.isBotThinking.value)
    }
}
