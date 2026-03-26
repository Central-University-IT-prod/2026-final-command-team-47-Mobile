package com.prod.prodfinal.data.api.dto

/**
 * Aggregated health status of all backend services.
 */
data class AllServicesHealthDto(
    val match: ServiceHealthResult,
    val player: ServiceHealthResult,
    val cards: ServiceHealthResult,
    val shop: ServiceHealthResult
)

sealed class ServiceHealthResult {
    data class Success(val health: HealthResponseDto) : ServiceHealthResult()
    data class Error(val message: String) : ServiceHealthResult()
}
