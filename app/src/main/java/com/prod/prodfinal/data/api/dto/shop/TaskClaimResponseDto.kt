package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaskClaimResponseDto(
    @SerialName("taskId") val taskId: String,
    @SerialName("rewardCoins") val rewardCoins: Int,
    @SerialName("coinsBalance") val coinsBalance: Int,
    @SerialName("claimedAt") val claimedAt: String
)
