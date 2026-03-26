package com.prod.prodfinal.feature.result

import androidx.lifecycle.SavedStateHandle
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.MatchResultData
import com.prod.prodfinal.domain.usecase.PersistMatchResultUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ResultViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var persistMatchResultUseCase: PersistMatchResultUseCase
    private lateinit var debugLogger: DebugLogger

    private val winResultData = MatchResultData(newRating = 1025, ratingChange = 25, coinsEarned = 100)
    private val lossResultData = MatchResultData(newRating = 985, ratingChange = -15, coinsEarned = 20)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        persistMatchResultUseCase = mockk()
        debugLogger = mockk(relaxed = true)
        coEvery { persistMatchResultUseCase(true) } returns winResultData
        coEvery { persistMatchResultUseCase(false) } returns lossResultData
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(won: Boolean, playerScore: Int = 5, enemyScore: Int = 3) =
        ResultViewModel(
            savedStateHandle = SavedStateHandle(
                mapOf("won" to won, "playerScore" to playerScore, "enemyScore" to enemyScore)
            ),
            persistMatchResultUseCase = persistMatchResultUseCase,
            debugLogger = debugLogger
        )

    @Test
    fun `result isWin is true when won is true`() = runTest {
        val vm = buildViewModel(won = true)
        advanceUntilIdle()
        val result = vm.result.value
        assertTrue(result.isWin)
    }

    @Test
    fun `result isWin is false when won is false`() = runTest {
        val vm = buildViewModel(won = false)
        advanceUntilIdle()
        val result = vm.result.value
        assertFalse(result.isWin)
    }

    @Test
    fun `result ratingChange is +25 on win`() = runTest {
        val vm = buildViewModel(won = true)
        advanceUntilIdle()
        assertEquals(25, vm.result.value.ratingChange)
    }

    @Test
    fun `result ratingChange is -15 on loss`() = runTest {
        val vm = buildViewModel(won = false)
        advanceUntilIdle()
        assertEquals(-15, vm.result.value.ratingChange)
    }

    @Test
    fun `result coinsReward is 100 on win`() = runTest {
        val vm = buildViewModel(won = true)
        advanceUntilIdle()
        assertEquals(100, vm.result.value.coinsReward)
    }

    @Test
    fun `result coinsReward is 20 on loss`() = runTest {
        val vm = buildViewModel(won = false)
        advanceUntilIdle()
        assertEquals(20, vm.result.value.coinsReward)
    }

    @Test
    fun `result contains playerScore and enemyScore from saved state`() = runTest {
        val vm = buildViewModel(won = true, playerScore = 7, enemyScore = 2)
        advanceUntilIdle()
        val result = vm.result.value
        assertEquals(7, result.playerScore)
        assertEquals(2, result.enemyScore)
    }

    @Test
    fun `init calls persistMatchResultUseCase with true when won`() = runTest {
        val vm = buildViewModel(won = true)
        advanceUntilIdle()
        coVerify { persistMatchResultUseCase(true) }
    }

    @Test
    fun `init calls persistMatchResultUseCase with false when lost`() = runTest {
        val vm = buildViewModel(won = false)
        advanceUntilIdle()
        coVerify { persistMatchResultUseCase(false) }
    }

    @Test
    fun `init does not crash when persistMatchResultUseCase throws`() = runTest {
        coEvery { persistMatchResultUseCase(any()) } throws RuntimeException("Server error")
        val vm = buildViewModel(won = true)
        advanceUntilIdle()
        // ViewModel should still be usable, result keeps fallback values
        val result = vm.result.value
        assertTrue(result.isWin)
        assertEquals(25, result.ratingChange)
        assertEquals(100, result.coinsReward)
    }
}
