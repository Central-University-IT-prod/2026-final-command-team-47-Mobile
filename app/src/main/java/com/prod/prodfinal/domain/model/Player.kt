package com.prod.prodfinal.domain.model

data class Player(
    val id: String,
    val username: String,
    val phone: String = "",
    val avatarUrl: String,
    val status: String = "ACTIVE",
    val rank: Int,
    val rankTitle: String,
    val rating: Int,
    val level: Int = 1,
    val experience: Int = 0,
    val wins: Int,
    val losses: Int,
    val winRate: Float,
    val totalCards: Int,
    val coins: Int,
    val matchesPlayed: Int
)
