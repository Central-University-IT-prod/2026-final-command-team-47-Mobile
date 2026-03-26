package com.prod.prodfinal.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Request body for POST /api/v1/matches/find per OpenAPI spec.
 * Backend expects gameMode, startWithBot, optionally friendId, modifiers (rule mode) and difficulty (for bot).
 */
@Serializable
data class MatchFindRequestDto(
    @SerialName("gameMode") val gameMode: String,
    @SerialName("friendId") val friendId: String? = null,
    @SerialName("startWithBot") val startWithBot: Boolean,
    @SerialName("modifiers") val modifiers: List<String> = emptyList(),
    @SerialName("difficulty") val difficulty: String? = null
)

@Serializable
data class CancelMatchmakingResponseDto(
    @SerialName("status") val status: String,
    @SerialName("message") val message: String
)
