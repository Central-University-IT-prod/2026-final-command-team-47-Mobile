package com.prod.prodfinal.data.repository

import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.TokenResponseDto
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.domain.model.AuthResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RemoteAuthRepositoryTest {

    private lateinit var playerApi: PlayerApi
    private lateinit var authSessionDataStore: AuthSessionDataStore
    private lateinit var repository: RemoteAuthRepositoryImpl

    private val tokenResponse = TokenResponseDto(
        accessToken = "access_123",
        refreshToken = "refresh_456",
        accessTokenExpiresAt = "2026-03-20T12:00:00Z",
        refreshTokenExpiresAt = "2026-03-27T12:00:00Z",
        userId = "user-uuid-1"
    )

    @Before
    fun setup() {
        playerApi = mockk()
        authSessionDataStore = mockk(relaxed = true)
        every { authSessionDataStore.sessionFlow } returns flowOf(null)
        every { authSessionDataStore.isLoggedInFlow } returns flowOf(false)
        coEvery { authSessionDataStore.saveSession(any()) } returns Unit
        coEvery { authSessionDataStore.clearSession() } returns Unit
        repository = RemoteAuthRepositoryImpl(playerApi, authSessionDataStore)
    }

    @Test
    fun `register success saves session and returns Success`() = runTest {
        coEvery { playerApi.register(any()) } returns tokenResponse

        val result = repository.register("test@example.com", "TestUser", "password123")

        assertTrue(result is AuthResult.Success)
        assertEquals("user-uuid-1", (result as AuthResult.Success).userId)
        coVerify(exactly = 1) { authSessionDataStore.saveSession(any()) }
    }

    @Test
    fun `login success saves session and returns Success`() = runTest {
        coEvery { playerApi.login(any()) } returns tokenResponse

        val result = repository.login("test@example.com", "password123")

        assertTrue(result is AuthResult.Success)
        assertEquals("user-uuid-1", (result as AuthResult.Success).userId)
        coVerify(exactly = 1) { authSessionDataStore.saveSession(any()) }
    }

    @Test
    fun `logout clears session`() = runTest {
        repository.logout()
        coVerify(exactly = 1) { authSessionDataStore.clearSession() }
    }
}
