package com.prod.prodfinal.data.api.dto.catalog

import com.prod.prodfinal.core.network.ApiConstants
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CardResponseDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("rarity") val rarity: String,
    @SerialName("topPower") val topPower: Int,
    @SerialName("rightPower") val rightPower: Int,
    @SerialName("bottomPower") val bottomPower: Int,
    @SerialName("leftPower") val leftPower: Int,
    @SerialName("artworkUrl") val artworkUrl: String? = null
) {
    fun toDomain(isLocked: Boolean = false): Card = Card(
        id = id,
        name = name,
        top = topPower,
        bottom = bottomPower,
        left = leftPower,
        right = rightPower,
        rarity = parseRarity(rarity),
        isLocked = isLocked,
        artworkUrl = ApiConstants.resolveArtworkUrl(artworkUrl)
    )

    private fun parseRarity(value: String): CardRarity = when (value.uppercase()) {
        "RARE" -> CardRarity.RARE
        "EPIC" -> CardRarity.EPIC
        "LEGENDARY" -> CardRarity.LEGENDARY
        else -> CardRarity.COMMON
    }
}
