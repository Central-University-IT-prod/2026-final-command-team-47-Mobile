package com.prod.prodfinal.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Standard error response from backend (8082, 8083, 8084).
 * Shop API (8084) uses "error" instead of "code"; Match service (8080) may return MatchmakingResponseDto on 400.
 */
@Serializable
data class ErrorResponseDto(
    @SerialName("code") val code: String? = null,
    @SerialName("error") val error: String? = null,
    @SerialName("message") val message: String? = null,
    @SerialName("timestamp") val timestamp: String? = null
)

