package com.prod.prodfinal.data.api.dto.shop

import com.prod.prodfinal.core.network.ApiConstants
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShopCardPreviewResponseDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("rarity") val rarity: String,
    @SerialName("topPower") val topPower: Int,
    @SerialName("rightPower") val rightPower: Int,
    @SerialName("bottomPower") val bottomPower: Int,
    @SerialName("leftPower") val leftPower: Int,
    @SerialName("artworkUrl") val artworkUrl: String? = null
) {
    fun toCard(): Card = Card(
        id = id,
        name = name,
        top = topPower,
        bottom = bottomPower,
        left = leftPower,
        right = rightPower,
        rarity = parseRarity(rarity),
        isLocked = false,
        artworkUrl = ApiConstants.resolveArtworkUrl(artworkUrl)
    )

    private fun parseRarity(value: String): CardRarity = when (value.uppercase()) {
        "RARE" -> CardRarity.RARE
        "EPIC" -> CardRarity.EPIC
        "LEGENDARY" -> CardRarity.LEGENDARY
        else -> CardRarity.COMMON
    }
}
