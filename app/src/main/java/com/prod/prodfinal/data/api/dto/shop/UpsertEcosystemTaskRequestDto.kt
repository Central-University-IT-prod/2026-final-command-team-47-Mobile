package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpsertEcosystemTaskRequestDto(
    @SerialName("id") val id: String? = null,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String? = null,
    @SerialName("actionLabel") val actionLabel: String,
    @SerialName("rewardCoins") val rewardCoins: Int,
    @SerialName("targetProgress") val targetProgress: Int,
    @SerialName("simulationProgressStep") val simulationProgressStep: Int,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("displayOrder") val displayOrder: Int
)
