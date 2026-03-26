package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveMatchStateUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    operator fun invoke(): Flow<MatchState?> = repository.getMatchState()
}
