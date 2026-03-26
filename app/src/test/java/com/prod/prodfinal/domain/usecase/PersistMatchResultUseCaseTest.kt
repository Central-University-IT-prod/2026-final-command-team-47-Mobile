package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.MatchResultData
import com.prod.prodfinal.domain.repository.MatchRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PersistMatchResultUseCaseTest {

    private val repository: MatchRepository = mockk()
    private val useCase = PersistMatchResultUseCase(repository)

    private val winResult = MatchResultData(newRating = 1025, ratingChange = 25, coinsEarned = 100)
    private val lossResult = MatchResultData(newRating = 985, ratingChange = -15, coinsEarned = 20)

    @Test
    fun `invoke delegates to repository with isWin = true`() = runTest {
        coEvery { repository.persistMatchResult(true) } returns winResult
        useCase(true)
        coVerify { repository.persistMatchResult(true) }
    }

    @Test
    fun `invoke delegates to repository with isWin = false`() = runTest {
        coEvery { repository.persistMatchResult(false) } returns lossResult
        useCase(false)
        coVerify { repository.persistMatchResult(false) }
    }

    @Test
    fun `invoke returns repository result on win`() = runTest {
        coEvery { repository.persistMatchResult(true) } returns winResult
        val result = useCase(true)
        assertEquals(winResult, result)
    }

    @Test
    fun `invoke returns repository result on loss`() = runTest {
        coEvery { repository.persistMatchResult(false) } returns lossResult
        val result = useCase(false)
        assertEquals(lossResult, result)
    }
}
