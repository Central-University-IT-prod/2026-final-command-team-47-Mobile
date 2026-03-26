package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.MatchResultData
import com.prod.prodfinal.domain.repository.MatchRepository
import javax.inject.Inject

class PersistMatchResultUseCase @Inject constructor(
    private val repository: MatchRepository
) {
    suspend operator fun invoke(isWin: Boolean): MatchResultData =
        repository.persistMatchResult(isWin)
}
