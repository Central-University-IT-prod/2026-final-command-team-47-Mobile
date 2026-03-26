package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.ShopApi
import com.prod.prodfinal.data.api.dto.shop.TaskClaimResponseDto
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.model.TaskClaimResult
import com.prod.prodfinal.domain.repository.EcosystemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealEcosystemRepositoryImpl @Inject constructor(
    private val shopApi: ShopApi,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : EcosystemRepository {

    override fun getTasks(): Flow<List<EcosystemTask>> = flow {
        val result = safeApiCall(debugLogger, "RealEcosystemRepo") { shopApi.getTasks() }
        when (result) {
            is ApiResult.Success -> emit(result.data.map { it.toDomain() })
            is ApiResult.Error -> {
                debugLogger.log("getTasks error ${result.code}: ${result.message}", "RealEcosystemRepo")
                emit(emptyList())
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getTasks network error: ${result.throwable.message}", "RealEcosystemRepo")
                emit(emptyList())
            }
        }
    }

    override suspend fun simulateTask(taskId: String): Result<EcosystemTask> {
        val result = safeApiCall(debugLogger, "RealEcosystemRepo") {
            shopApi.simulateTask(taskId)
        }
        return when (result) {
            is ApiResult.Success -> Result.success(result.data.task.toDomain())
            is ApiResult.Error -> Result.failure(Exception(result.message))
            is ApiResult.NetworkError -> Result.failure(result.throwable)
        }
    }

    override suspend fun claimTask(taskId: String): Result<TaskClaimResult> {
        val requestId = UUID.randomUUID().toString()
        val result = safeApiCall(debugLogger, "RealEcosystemRepo") {
            shopApi.claimTask(taskId = taskId, requestId = requestId)
        }
        return when (result) {
            is ApiResult.Success -> {
                apiCache.invalidate(ApiCache.KEY_PROGRESS)
                Result.success(result.data.toDomain())
            }
            is ApiResult.Error -> Result.failure(Exception(result.message))
            is ApiResult.NetworkError -> Result.failure(result.throwable)
        }
    }
}

private fun TaskClaimResponseDto.toDomain(): TaskClaimResult = TaskClaimResult(
    taskId = taskId,
    rewardCoins = rewardCoins,
    coinsBalance = coinsBalance,
    claimedAt = claimedAt
)
