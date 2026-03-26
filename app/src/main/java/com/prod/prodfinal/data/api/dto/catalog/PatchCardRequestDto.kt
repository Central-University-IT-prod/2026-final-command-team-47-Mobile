package com.prod.prodfinal.data.api.dto.catalog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PatchCardRequestDto(
    @SerialName("topPower") val topPower: Int? = null,
    @SerialName("rightPower") val rightPower: Int? = null,
    @SerialName("bottomPower") val bottomPower: Int? = null,
    @SerialName("leftPower") val leftPower: Int? = null,
    @SerialName("name") val name: String? = null,
    @SerialName("rarity") val rarity: String? = null,
    @SerialName("artworkUrl") val artworkUrl: String? = null,
    @SerialName("authorId") val authorId: String,
    @SerialName("reason") val reason: String
)
