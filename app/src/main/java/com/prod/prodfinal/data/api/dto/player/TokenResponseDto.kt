package com.prod.prodfinal.data.api.dto.player

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TokenResponseDto(
    @SerialName("accessToken") val accessToken: String,
    @SerialName("refreshToken") val refreshToken: String,
    @SerialName("accessTokenExpiresAt") val accessTokenExpiresAt: String,
    @SerialName("refreshTokenExpiresAt") val refreshTokenExpiresAt: String,
    @SerialName("userId") val userId: String
)
