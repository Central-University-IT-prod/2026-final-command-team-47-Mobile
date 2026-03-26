package com.prod.prodfinal.data.api.dto.shop

import com.prod.prodfinal.domain.model.EcosystemTask
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EcosystemTaskResponseDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("actionLabel") val actionLabel: String,
    @SerialName("rewardCoins") val rewardCoins: Int,
    @SerialName("targetProgress") val targetProgress: Int,
    @SerialName("currentProgress") val currentProgress: Int,
    @SerialName("completed") val isCompleted: Boolean,
    @SerialName("claimed") val isClaimed: Boolean,
    @SerialName("canClaim") val canClaim: Boolean
) {
    fun toDomain(): EcosystemTask = EcosystemTask(
        id = id,
        title = title,
        description = description,
        actionLabel = actionLabel,
        rewardCoins = rewardCoins,
        targetProgress = targetProgress,
        currentProgress = currentProgress,
        isCompleted = isCompleted,
        isClaimed = isClaimed,
        canClaim = canClaim
    )
}
