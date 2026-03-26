package com.prod.prodfinal.data.api.dto.shop

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DropPoolSummaryDto(
    @SerialName("standardEntries") val standardEntries: Int,
    @SerialName("guaranteedEntries") val guaranteedEntries: Int
)
