package com.prod.prodfinal.data.api.dto.player

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UnlockCardRequestDto(
    @SerialName("cardId") val cardId: String
)
