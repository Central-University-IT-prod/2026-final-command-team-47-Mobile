package com.prod.prodfinal.domain.model

data class EcosystemTask(
    val id: String,
    val title: String,
    val description: String,
    val actionLabel: String,
    val rewardCoins: Int,
    val targetProgress: Int,
    val currentProgress: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean,
    val canClaim: Boolean
)
