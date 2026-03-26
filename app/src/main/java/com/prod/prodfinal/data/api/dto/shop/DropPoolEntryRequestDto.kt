package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DropPoolEntryRequestDto(
    @SerialName("cardId") val cardId: String,
    @SerialName("poolType") val poolType: String,
    @SerialName("weight") val weight: Int,
    @SerialName("enabled") val enabled: Boolean
)
