package com.prod.prodfinal.domain.model

data class EcosystemAction(
    val id: String,
    val type: String,
    val rewardCardIds: List<String>
)
