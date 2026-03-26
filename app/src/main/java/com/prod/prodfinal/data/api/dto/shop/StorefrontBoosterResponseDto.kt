package com.prod.prodfinal.data.api.dto.shop

import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.CardRarity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StorefrontBoosterResponseDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("description") val description: String? = null,
    @SerialName("priceCoins") val priceCoins: Int,
    @SerialName("cardsPerPack") val cardsPerPack: Int,
    @SerialName("guaranteedCards") val guaranteedCards: Int,
    @SerialName("previewCards") val previewCards: List<ShopCardPreviewResponseDto> = emptyList(),
    @SerialName("dropPoolSummary") val dropPoolSummary: DropPoolSummaryDto? = null
) {
    fun toBoosterPack(): BoosterPack {
        val bestRarity = previewCards.maxByOrNull { rarityOrdinal(it.rarity) }?.rarity ?: "COMMON"
        val dropProbabilities = buildMap<CardRarity, Float> {
            put(CardRarity.COMMON, if (bestRarity.equals("COMMON", true)) 0.7f else 0f)
            put(CardRarity.RARE, if (bestRarity.equals("RARE", true)) 0.5f else if (bestRarity.equals("EPIC", true) || bestRarity.equals("LEGENDARY", true)) 0f else 0.25f)
            put(CardRarity.EPIC, if (bestRarity.equals("EPIC", true)) 0.5f else if (bestRarity.equals("LEGENDARY", true)) 0f else 0.05f)
            put(CardRarity.LEGENDARY, if (bestRarity.equals("LEGENDARY", true)) 0.05f else 0f)
        }
        return BoosterPack(
            id = id,
            name = name,
            price = priceCoins,
            dropProbabilities = dropProbabilities
        )
    }

    private fun rarityOrdinal(rarity: String): Int = when (rarity.uppercase()) {
        "COMMON" -> 0
        "RARE" -> 1
        "EPIC" -> 2
        "LEGENDARY" -> 3
        else -> 0
    }
}
