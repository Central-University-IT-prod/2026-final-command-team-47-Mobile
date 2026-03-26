package com.prod.prodfinal.data.api.dto.season

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdminUpsertSeasonRequestDto(
    @SerialName("name") val name: String,
    @SerialName("startsAt") val startsAt: String,
    @SerialName("endsAt") val endsAt: String
)

@Serializable
data class AdminSeasonResponseDto(
    @SerialName("seasonId") val seasonId: String,
    @SerialName("name") val name: String,
    @SerialName("startsAt") val startsAt: String,
    @SerialName("endsAt") val endsAt: String,
    @SerialName("active") val active: Boolean = true
)
