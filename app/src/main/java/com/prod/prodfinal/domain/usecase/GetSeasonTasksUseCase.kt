package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.SeasonTask
import com.prod.prodfinal.domain.repository.SeasonRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSeasonTasksUseCase @Inject constructor(
    private val repository: SeasonRepository
) {
    operator fun invoke(): Flow<List<SeasonTask>> = repository.getSeasonTasks()
}
