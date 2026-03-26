package com.prod.prodfinal.data.api.dto.season

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CurrentSeasonResponseDto(
    @SerialName("seasonId") val seasonId: String,
    @SerialName("name") val name: String,
    @SerialName("startsAt") val startsAt: String,
    @SerialName("endsAt") val endsAt: String,
    @SerialName("myPosition") val myPosition: Int? = null,
    @SerialName("mySeasonRating") val mySeasonRating: Int? = null,
    @SerialName("topPlayers") val topPlayers: List<SeasonLeaderboardEntryDto> = emptyList()
)

@Serializable
data class SeasonLeaderboardEntryDto(
    @SerialName("position") val position: Int,
    @SerialName("userId") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("avatarUrl") val avatarUrl: String? = null,
    @SerialName("rankTitle") val rankTitle: String? = null,
    @SerialName("seasonRating") val seasonRating: Int,
    @SerialName("seasonWins") val seasonWins: Int = 0,
    @SerialName("seasonLosses") val seasonLosses: Int = 0
)
