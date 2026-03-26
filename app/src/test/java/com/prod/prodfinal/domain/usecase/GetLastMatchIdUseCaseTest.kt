package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.core.preferences.PlayerPreferences
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetLastMatchIdUseCaseTest {

    private val playerPreferences: PlayerPreferences = mockk()
    private val useCase = GetLastMatchIdUseCase(playerPreferences)

    @Test
    fun `invoke returns matchId when present`() {
        every { playerPreferences.getLastMatchId() } returns "match-abc"
        assertEquals("match-abc", useCase())
    }

    @Test
    fun `invoke returns null when no match is saved`() {
        every { playerPreferences.getLastMatchId() } returns null
        assertNull(useCase())
    }
}
