package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.CurrentSeason
import com.prod.prodfinal.domain.repository.SeasonRepository
import javax.inject.Inject

class GetCurrentSeasonUseCase @Inject constructor(
    private val repository: SeasonRepository
) {
    suspend operator fun invoke(): CurrentSeason? = repository.getCurrentSeason()
}
