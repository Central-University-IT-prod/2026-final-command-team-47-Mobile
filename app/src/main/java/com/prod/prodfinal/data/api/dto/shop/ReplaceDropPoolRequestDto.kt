package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReplaceDropPoolRequestDto(
    @SerialName("entries") val entries: List<DropPoolEntryRequestDto>
)
