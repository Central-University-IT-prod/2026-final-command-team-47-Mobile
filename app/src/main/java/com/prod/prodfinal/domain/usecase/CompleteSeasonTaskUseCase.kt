package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.SeasonRepository
import javax.inject.Inject

class CompleteSeasonTaskUseCase @Inject constructor(
    private val repository: SeasonRepository
) {
    suspend operator fun invoke(taskId: String): Result<Int> =
        repository.completeTask(taskId)
}
