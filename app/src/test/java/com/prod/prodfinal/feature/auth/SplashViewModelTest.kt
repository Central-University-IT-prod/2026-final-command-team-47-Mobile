package com.prod.prodfinal.feature.auth

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.usecase.GetCardsUseCase
import com.prod.prodfinal.domain.usecase.GetDecksUseCase
import com.prod.prodfinal.domain.usecase.GetLastMatchIdUseCase
import com.prod.prodfinal.domain.usecase.IsFirstLaunchUseCase
import com.prod.prodfinal.domain.usecase.auth.IsLoggedInUseCase
import com.prod.prodfinal.feature.auth.splash.SplashViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var isLoggedInUseCase: IsLoggedInUseCase
    private lateinit var getLastMatchIdUseCase: GetLastMatchIdUseCase
    private lateinit var isFirstLaunchUseCase: IsFirstLaunchUseCase
    private lateinit var getCardsUseCase: GetCardsUseCase
    private lateinit var getDecksUseCase: GetDecksUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        isLoggedInUseCase = mockk()
        getLastMatchIdUseCase = mockk()
        isFirstLaunchUseCase = mockk()
        getCardsUseCase = mockk(relaxed = true)
        getDecksUseCase = mockk(relaxed = true)
        every { isFirstLaunchUseCase() } returns false
        every { getCardsUseCase() } returns flowOf(emptyList<Card>())
        every { getDecksUseCase() } returns flowOf(emptyList<Deck>())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel() = SplashViewModel(
        isLoggedInUseCase,
        getLastMatchIdUseCase,
        isFirstLaunchUseCase,
        getCardsUseCase,
        getDecksUseCase
    )

    @Test
    fun `initial state is Loading`() {
        every { isLoggedInUseCase() } returns flowOf(true)
        every { getLastMatchIdUseCase() } returns null
        val vm = buildViewModel()
        assertEquals(SplashViewModel.SplashState.Loading, vm.state.value)
    }

    @Test
    fun `emits NotAuthenticated when user is not logged in`() = runTest {
        every { isLoggedInUseCase() } returns flowOf(false)
        every { getLastMatchIdUseCase() } returns null
        val vm = buildViewModel()
        advanceUntilIdle()
        assertEquals(SplashViewModel.SplashState.NotAuthenticated, vm.state.value)
    }

    @Test
    fun `emits Authenticated when logged in and no active match`() = runTest {
        every { isLoggedInUseCase() } returns flowOf(true)
        every { getLastMatchIdUseCase() } returns null
        val vm = buildViewModel()
        advanceUntilIdle()
        assertEquals(SplashViewModel.SplashState.Authenticated, vm.state.value)
    }

    @Test
    fun `emits HasActiveMatch when logged in and lastMatchId is present`() = runTest {
        every { isLoggedInUseCase() } returns flowOf(true)
        every { getLastMatchIdUseCase() } returns "match-123"
        val vm = buildViewModel()
        advanceUntilIdle()
        assertEquals(SplashViewModel.SplashState.HasActiveMatch, vm.state.value)
    }

    @Test
    fun `state is still Loading before 800ms delay elapses`() = runTest {
        every { isLoggedInUseCase() } returns flowOf(true)
        every { getLastMatchIdUseCase() } returns null
        val vm = buildViewModel()
        advanceTimeBy(400)
        assertEquals(SplashViewModel.SplashState.Loading, vm.state.value)
    }

    @Test
    fun `state resolves after 800ms delay`() = runTest {
        every { isLoggedInUseCase() } returns flowOf(true)
        every { getLastMatchIdUseCase() } returns null
        val vm = buildViewModel()
        advanceTimeBy(900)
        advanceUntilIdle()
        assertEquals(SplashViewModel.SplashState.Authenticated, vm.state.value)
    }
}
