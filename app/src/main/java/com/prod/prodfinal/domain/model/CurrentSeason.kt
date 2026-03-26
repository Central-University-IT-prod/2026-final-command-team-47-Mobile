package com.prod.prodfinal.domain.model

data class CurrentSeason(
    val seasonId: String,
    val name: String,
    val startsAt: String,
    val endsAt: String,
    val myPosition: Int?,
    val mySeasonRating: Int?,
    val topPlayers: List<SeasonLeaderboardEntry>
)

data class SeasonLeaderboardEntry(
    val position: Int,
    val userId: String,
    val username: String,
    val avatarUrl: String?,
    val rankTitle: String?,
    val seasonRating: Int,
    val seasonWins: Int,
    val seasonLosses: Int
)
