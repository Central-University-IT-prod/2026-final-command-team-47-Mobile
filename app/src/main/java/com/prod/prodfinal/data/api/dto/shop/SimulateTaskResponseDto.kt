package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SimulateTaskResponseDto(
    @SerialName("task") val task: EcosystemTaskResponseDto
)
