package com.prod.prodfinal.domain.model

data class AuthSession(
    val userId: String,
    val username: String,
    val createdAt: Long,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val displayName: String? = null
)
