package com.prod.prodfinal.domain.model

data class TaskClaimResult(
    val taskId: String,
    val rewardCoins: Int,
    val coinsBalance: Int,
    val claimedAt: String
)
