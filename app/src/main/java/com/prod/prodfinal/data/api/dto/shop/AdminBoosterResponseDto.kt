package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminBoosterResponseDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("priceCoins") val priceCoins: Int,
    @SerialName("cardsPerPack") val cardsPerPack: Int,
    @SerialName("guaranteedCards") val guaranteedCards: Int,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("displayOrder") val displayOrder: Int,
    @SerialName("dropEntries") val dropEntries: Int
)
