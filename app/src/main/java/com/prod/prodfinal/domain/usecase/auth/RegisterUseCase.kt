package com.prod.prodfinal.domain.usecase.auth

import com.prod.prodfinal.domain.model.AuthResult
import com.prod.prodfinal.domain.repository.AuthRepository
import javax.inject.Inject

private val EMAIL_REGEX = Regex("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, displayName: String?, password: String): AuthResult {
        if (email.isBlank()) {
            return AuthResult.Error("email_empty")
        }
        if (!email.trim().matches(EMAIL_REGEX)) {
            return AuthResult.Error("email_invalid")
        }
        if (displayName != null && (displayName.length < 2 || displayName.length > 32)) {
            return AuthResult.Error("displayname_length")
        }
        if (password.length < 8) {
            return AuthResult.Error("password_too_short")
        }
        if (!password.any { it.isDigit() }) {
            return AuthResult.Error("password_no_digits")
        }
        if (!password.any { it.isLetter() }) {
            return AuthResult.Error("password_no_letters")
        }
        return authRepository.register(email.trim(), displayName?.trim()?.takeIf { it.isNotBlank() }, password)
    }
}
