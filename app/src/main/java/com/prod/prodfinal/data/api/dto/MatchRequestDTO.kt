package com.prod.prodfinal.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Request body for POST /api/v1/matches/{matchId}/moves per OpenAPI spec. */
@Serializable
data class MakeMoveRequestDto(
    @SerialName("moveId") val moveId: String? = null,
    @SerialName("cardId") val cardId: String,
    @SerialName("position") val position: Int
)