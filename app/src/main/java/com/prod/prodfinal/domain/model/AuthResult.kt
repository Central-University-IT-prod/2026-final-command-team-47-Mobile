package com.prod.prodfinal.domain.model

sealed class AuthResult {
    data class Success(
        val userId: String,
        val username: String,
        val accessToken: String,
        val refreshToken: String,
        val displayName: String?
    ) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
