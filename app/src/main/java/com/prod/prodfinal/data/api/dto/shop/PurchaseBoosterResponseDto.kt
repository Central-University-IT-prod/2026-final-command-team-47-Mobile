package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PurchaseBoosterResponseDto(
    @SerialName("purchaseId") val purchaseId: String,
    @SerialName("requestId") val requestId: String,
    @SerialName("boosterId") val boosterId: String,
    @SerialName("boosterName") val boosterName: String,
    @SerialName("priceCoins") val priceCoins: Int,
    @SerialName("remainingCoins") val remainingCoins: Int,
    @SerialName("grantedCards") val grantedCards: List<ShopCardPreviewResponseDto>,
    @SerialName("purchasedAt") val purchasedAt: String
)
