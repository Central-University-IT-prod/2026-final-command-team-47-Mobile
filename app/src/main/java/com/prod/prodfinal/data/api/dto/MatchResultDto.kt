package com.prod.prodfinal.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Request body for POST /api/v1/matches/{matchId}/result */
@Serializable
data class PersistMatchResultRequestDto(
    @SerialName("playerId") val playerId: String
)

/** Response from POST /api/v1/matches/{matchId}/result */
@Serializable
data class MatchResultDto(
    @SerialName("newRating") val newRating: Int,
    @SerialName("coinsEarned") val coinsEarned: Int,
    @SerialName("ratingChange") val ratingChange: Int,
    @SerialName("newWins") val newWins: Int? = null,
    @SerialName("newLosses") val newLosses: Int? = null
)
