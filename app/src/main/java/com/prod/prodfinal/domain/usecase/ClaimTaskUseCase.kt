package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.TaskClaimResult
import com.prod.prodfinal.domain.repository.EcosystemRepository
import javax.inject.Inject

class ClaimTaskUseCase @Inject constructor(
    private val repository: EcosystemRepository
) {
    suspend operator fun invoke(taskId: String): Result<TaskClaimResult> =
        repository.claimTask(taskId)
}
