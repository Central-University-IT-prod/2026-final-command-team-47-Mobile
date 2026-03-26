package com.prod.prodfinal.domain.model

data class SeasonTask(
    val id: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val isCompleted: Boolean
)
