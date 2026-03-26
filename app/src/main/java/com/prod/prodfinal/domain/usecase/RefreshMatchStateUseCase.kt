package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import javax.inject.Inject

/**
 * One-shot refresh of current match state from server.
 * Use before makeMove in PvP to reduce stale-state 400 errors.
 */
class RefreshMatchStateUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(): MatchState? = repository.refreshMatchState()
}
