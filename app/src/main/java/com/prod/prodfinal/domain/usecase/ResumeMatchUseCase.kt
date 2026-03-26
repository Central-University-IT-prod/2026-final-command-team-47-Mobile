package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ResumeMatchUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    operator fun invoke(matchId: String): Flow<MatchState> = repository.resumeMatch(matchId)
}
