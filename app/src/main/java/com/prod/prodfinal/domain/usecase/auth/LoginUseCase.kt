package com.prod.prodfinal.domain.usecase.auth

import com.prod.prodfinal.domain.model.AuthResult
import com.prod.prodfinal.domain.repository.AuthRepository
import javax.inject.Inject

private val EMAIL_REGEX = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult.Error("fields_empty")
        }
        if (!email.trim().matches(EMAIL_REGEX)) {
            return AuthResult.Error("email_invalid")
        }
        return authRepository.login(email.trim(), password)
    }
}
