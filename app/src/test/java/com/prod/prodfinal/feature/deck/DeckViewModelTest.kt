package com.prod.prodfinal.feature.deck

import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.usecase.CreateDeckUseCase
import com.prod.prodfinal.domain.usecase.DeleteDeckUseCase
import com.prod.prodfinal.domain.usecase.GetCardsUseCase
import com.prod.prodfinal.domain.usecase.GetDeckUseCase
import com.prod.prodfinal.domain.usecase.GetDecksUseCase
import com.prod.prodfinal.domain.usecase.RefreshDecksUseCase
import com.prod.prodfinal.domain.usecase.SetActiveDeckUseCase
import com.prod.prodfinal.domain.usecase.UpdateDeckUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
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
class DeckViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getCardsUseCase: GetCardsUseCase
    private lateinit var getDecksUseCase: GetDecksUseCase
    private lateinit var refreshDecksUseCase: RefreshDecksUseCase
    private lateinit var getDeckUseCase: GetDeckUseCase
    private lateinit var updateDeckUseCase: UpdateDeckUseCase
    private lateinit var createDeckUseCase: CreateDeckUseCase
    private lateinit var deleteDeckUseCase: DeleteDeckUseCase
    private lateinit var setActiveDeckUseCase: SetActiveDeckUseCase
    private lateinit var debugLogger: DebugLogger
    private lateinit var viewModel: DeckViewModel

    private val card1 = Card("c1", "Карта 1", 5, 5, 5, 5, CardRarity.COMMON)
    private val card2 = Card("c2", "Карта 2", 7, 3, 6, 4, CardRarity.RARE)
    private val card3 = Card("c3", "Карта 3", 9, 1, 8, 2, CardRarity.EPIC)
    private val card4 = Card("c4", "Карта 4", 4, 6, 3, 7, CardRarity.COMMON)
    private val card5 = Card("c5", "Карта 5", 8, 2, 7, 3, CardRarity.RARE)
    private val card6 = Card("c6", "Карта 6", 6, 4, 5, 5, CardRarity.COMMON)

    private val testDeck = Deck(id = "deck_1", name = "Тест", cards = emptyList())

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getCardsUseCase = mockk()
        getDecksUseCase = mockk()
        refreshDecksUseCase = mockk(relaxed = true)
        getDeckUseCase = mockk()
        updateDeckUseCase = mockk(relaxed = true)
        createDeckUseCase = mockk(relaxed = true)
        deleteDeckUseCase = mockk(relaxed = true)
        setActiveDeckUseCase = mockk(relaxed = true)
        debugLogger = mockk(relaxed = true)

        every { getCardsUseCase() } returns flowOf(listOf(card1, card2, card3, card4, card5, card6))
        every { getDecksUseCase() } returns flowOf(listOf(testDeck))
        every { getDeckUseCase("deck_1") } returns flowOf(testDeck)
        coEvery { createDeckUseCase(any()) } returns "deck_new"

        viewModel = DeckViewModel(
            getCardsUseCase,
            getDecksUseCase,
            refreshDecksUseCase,
            getDeckUseCase,
            updateDeckUseCase,
            createDeckUseCase,
            deleteDeckUseCase,
            setActiveDeckUseCase,
            debugLogger
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `addCard adds card to deck`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addCard(card1)
        assertTrue(viewModel.uiState.value.deckCards.any { it.id == card1.id })
    }

    @Test
    fun `addCard enforces max 5 card limit`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addCard(card1)
        viewModel.addCard(card2)
        viewModel.addCard(card3)
        viewModel.addCard(card4)
        viewModel.addCard(card5)
        viewModel.addCard(card6) // should be rejected
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(5, viewModel.uiState.value.deckCards.size)
    }

    @Test
    fun `addCard does not add duplicate cards`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addCard(card1)
        viewModel.addCard(card1) // duplicate
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.deckCards.filter { it.id == card1.id }.size)
    }

    @Test
    fun `removeCard removes card from deck`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.addCard(card1)
        viewModel.addCard(card2)
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.removeCard(card1.id)
        testDispatcher.scheduler.advanceUntilIdle()
        assertFalse(viewModel.uiState.value.deckCards.any { it.id == card1.id })
        assertTrue(viewModel.uiState.value.deckCards.any { it.id == card2.id })
    }

    @Test
    fun `removeCard on empty deck does not crash`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.removeCard("nonexistent")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.deckCards.size)
    }

    @Test
    fun `cards loaded successfully on init`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value.allCards
        assertTrue(state is UiState.Success)
        assertEquals(6, (state as UiState.Success).data.size)
    }
}
