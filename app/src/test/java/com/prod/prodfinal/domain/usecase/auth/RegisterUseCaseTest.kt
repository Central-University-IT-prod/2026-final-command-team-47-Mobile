package com.prod.prodfinal.domain.usecase.auth

import com.prod.prodfinal.domain.model.AuthResult
import com.prod.prodfinal.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterUseCaseTest {

    private val authRepository = mockk<AuthRepository>()
    private val useCase = RegisterUseCase(authRepository)

    @Test
    fun `returns email_empty when email is blank`() = runTest {
        val result = useCase("", "nick", "Password1")
        assertTrue(result is AuthResult.Error)
        assertEquals("email_empty", (result as AuthResult.Error).message)
    }

    @Test
    fun `returns email_invalid for malformed email`() = runTest {
        val result = useCase("notanemail", "nick", "Password1")
        assertTrue(result is AuthResult.Error)
        assertEquals("email_invalid", (result as AuthResult.Error).message)
    }

    @Test
    fun `returns password_too_short when less than 8 chars`() = runTest {
        val result = useCase("test@mail.com", "nick", "Pass1")
        assertTrue(result is AuthResult.Error)
        assertEquals("password_too_short", (result as AuthResult.Error).message)
    }

    @Test
    fun `returns password_no_digits when password has no digits`() = runTest {
        val result = useCase("test@mail.com", "nick", "PasswordOnly")
        assertTrue(result is AuthResult.Error)
        assertEquals("password_no_digits", (result as AuthResult.Error).message)
    }

    @Test
    fun `returns password_no_letters when password has no letters`() = runTest {
        val result = useCase("test@mail.com", "nick", "12345678")
        assertTrue(result is AuthResult.Error)
        assertEquals("password_no_letters", (result as AuthResult.Error).message)
    }

    @Test
    fun `calls repository when validation passes`() = runTest {
        coEvery { authRepository.register(any(), any(), any()) } returns AuthResult.Success(
            userId = "u1", username = "nick", accessToken = "t", refreshToken = "r", displayName = "nick"
        )
        val result = useCase("valid@mail.com", "nick", "Password1")
        assertTrue(result is AuthResult.Success)
    }
}
