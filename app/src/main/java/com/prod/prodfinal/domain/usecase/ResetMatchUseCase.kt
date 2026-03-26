package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.MatchRepository
import javax.inject.Inject

class ResetMatchUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke() {
        repository.resetMatch()
    }
}
