package com.prod.prodfinal.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeasonResponseDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("startDate") val startDate: String,
    @SerialName("endDate") val endDate: String,
    @SerialName("tasks") val tasks: List<SeasonTaskDto> = emptyList()
)

@Serializable
data class SeasonTaskDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("rewardCoins") val rewardCoins: Int,
    @SerialName("isCompleted") val isCompleted: Boolean = false
)

@Serializable
data class LeaderboardEntryDto(
    @SerialName("playerId") val playerId: String,
    @SerialName("username") val username: String,
    @SerialName("rating") val rating: Int,
    @SerialName("rank") val rank: Int,
    @SerialName("wins") val wins: Int = 0
)

@Serializable
data class CompleteTaskResponseDto(
    @SerialName("taskId") val taskId: String,
    @SerialName("reward") val reward: Int
)
