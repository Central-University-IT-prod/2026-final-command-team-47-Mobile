package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DropPoolEntryResponseDto(
    @SerialName("id") val id: String,
    @SerialName("cardId") val cardId: String,
    @SerialName("cardName") val cardName: String,
    @SerialName("rarity") val rarity: String,
    @SerialName("poolType") val poolType: String,
    @SerialName("weight") val weight: Int,
    @SerialName("enabled") val enabled: Boolean
)
