package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.model.TaskClaimResult
import kotlinx.coroutines.flow.Flow

interface EcosystemRepository {
    fun getTasks(): Flow<List<EcosystemTask>>
    suspend fun simulateTask(taskId: String): Result<EcosystemTask>
    suspend fun claimTask(taskId: String): Result<TaskClaimResult>
}
