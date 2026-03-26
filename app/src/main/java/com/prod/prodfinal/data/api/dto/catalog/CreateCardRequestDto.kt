package com.prod.prodfinal.data.api.dto.catalog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateCardRequestDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("rarity") val rarity: String,
    @SerialName("topPower") val topPower: Int,
    @SerialName("rightPower") val rightPower: Int,
    @SerialName("bottomPower") val bottomPower: Int,
    @SerialName("leftPower") val leftPower: Int,
    @SerialName("artworkUrl") val artworkUrl: String? = null
)
