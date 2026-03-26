package com.prod.prodfinal.data.api.dto.player

import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.model.Progress
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** User Service API: GET /api/v1/progress — ProgressResponse */
@Serializable
data class ProgressResponseDto(
    @SerialName("userId") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("avatarUrl") val avatarUrl: String? = null,
    @SerialName("rankTitle") val rankTitle: String,
    @SerialName("rating") val rating: Int,
    @SerialName("wins") val wins: Int,
    @SerialName("losses") val losses: Int,
    @SerialName("winRate") val winRate: Float,
    @SerialName("totalCards") val totalCards: Int,
    @SerialName("coins") val coins: Int,
    @SerialName("matchesPlayed") val matchesPlayed: Int,
    @SerialName("level") val level: Int,
    @SerialName("experience") val experience: Int,
    @SerialName("updatedAt") val updatedAt: String? = null
)

fun ProgressResponseDto.toPlayer(): Player = Player(
    id = userId,
    username = username,
    phone = "",
    avatarUrl = avatarUrl ?: "",
    status = "ACTIVE",
    rank = level.coerceAtLeast(1),
    rankTitle = rankTitle,
    rating = rating,
    level = level,
    experience = experience,
    wins = wins,
    losses = losses,
    winRate = winRate,
    totalCards = totalCards,
    coins = coins,
    matchesPlayed = matchesPlayed
)

fun ProgressResponseDto.toProgress(): Progress = Progress(
    level = level,
    experience = experience,
    experienceToNext = (level * 100).coerceAtLeast(100),
    totalMatches = matchesPlayed,
    winRate = winRate,
    currentStreak = 0,
    achievements = emptyList()
)
