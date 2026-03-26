package com.prod.prodfinal.data.api.dto.player

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LeaderboardEntryDto(
    @SerialName("position") val position: Int,
    @SerialName("userId") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("avatarUrl") val avatarUrl: String? = null,
    @SerialName("rankTitle") val rankTitle: String? = null,
    @SerialName("rating") val rating: Int,
    @SerialName("wins") val wins: Int,
    @SerialName("losses") val losses: Int,
    @SerialName("winRate") val winRate: Float,
    @SerialName("matchesPlayed") val matchesPlayed: Int,
    @SerialName("level") val level: Int? = null,
    @SerialName("coins") val coins: Int? = null,
    @SerialName("updatedAt") val updatedAt: String? = null
)

@Serializable
data class LeaderboardResponseDto(
    @SerialName("total") val total: Int,
    @SerialName("limit") val limit: Int,
    @SerialName("offset") val offset: Int,
    @SerialName("sortBy") val sortBy: String? = null,
    @SerialName("sortDir") val sortDir: String? = null,
    @SerialName("items") val items: List<LeaderboardEntryDto> = emptyList()
)
