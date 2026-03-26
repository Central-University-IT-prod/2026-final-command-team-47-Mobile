package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.repository.EcosystemRepository
import javax.inject.Inject

class SimulateTaskUseCase @Inject constructor(
    private val repository: EcosystemRepository
) {
    suspend operator fun invoke(taskId: String): Result<EcosystemTask> =
        repository.simulateTask(taskId)
}
