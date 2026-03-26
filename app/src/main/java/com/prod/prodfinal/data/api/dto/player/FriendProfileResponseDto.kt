package com.prod.prodfinal.data.api.dto.player

import com.prod.prodfinal.domain.model.Player
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** User Service API: GET /api/v1/players/me/friends/{friendId}/profile — FriendProfileResponse */
@Serializable
data class FriendProfileResponseDto(
    @SerialName("id") val id: Long,
    @SerialName("userId") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("avatarUrl") val avatarUrl: String? = null,
    @SerialName("rankTitle") val rankTitle: String,
    @SerialName("rating") val rating: Int,
    @SerialName("wins") val wins: Int,
    @SerialName("losses") val losses: Int,
    @SerialName("winRate") val winRate: Float,
    @SerialName("matchesPlayed") val matchesPlayed: Int
)

fun FriendProfileResponseDto.toPlayer(): Player = Player(
    id = userId,
    username = username,
    phone = "",
    avatarUrl = avatarUrl ?: "",
    status = "ACTIVE",
    rank = 1,
    rankTitle = rankTitle,
    rating = rating,
    level = 1,
    experience = 0,
    wins = wins,
    losses = losses,
    winRate = winRate,
    totalCards = 0,
    coins = 0,
    matchesPlayed = matchesPlayed
)
