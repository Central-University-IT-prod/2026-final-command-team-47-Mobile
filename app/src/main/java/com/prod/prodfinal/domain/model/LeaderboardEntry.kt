package com.prod.prodfinal.domain.model

data class LeaderboardEntry(
    val position: Int,
    val userId: String,
    val username: String,
    val avatarUrl: String?,
    val rankTitle: String?,
    val rating: Int,
    val wins: Int,
    val losses: Int,
    val winRate: Float,
    val matchesPlayed: Int,
    val level: Int,
    val coins: Int
)
