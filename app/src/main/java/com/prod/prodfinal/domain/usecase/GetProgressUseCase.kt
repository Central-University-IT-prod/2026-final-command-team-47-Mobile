package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Progress
import com.prod.prodfinal.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProgressUseCase @Inject constructor(
    private val repository: ProgressRepository
) {
    operator fun invoke(): Flow<Progress> = repository.getProgress()
}
