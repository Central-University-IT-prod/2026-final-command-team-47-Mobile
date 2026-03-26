package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.EcosystemTask
import com.prod.prodfinal.domain.repository.EcosystemRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEcosystemTasksUseCase @Inject constructor(
    private val repository: EcosystemRepository
) {
    operator fun invoke(): Flow<List<EcosystemTask>> = repository.getTasks()
}
