package com.prod.prodfinal.data.api.dto.player

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UpsertDeckRequestDto(
    @SerialName("name") val name: String,
    @SerialName("cardIds") val cardIds: List<String>
)
