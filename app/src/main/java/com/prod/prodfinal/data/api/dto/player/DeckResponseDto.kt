package com.prod.prodfinal.data.api.dto.player

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeckResponseDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("cardIds") val cardIds: List<String>,
    @SerialName("active") val isActive: Boolean
)
