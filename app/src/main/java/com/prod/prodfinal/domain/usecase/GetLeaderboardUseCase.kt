package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.LeaderboardEntry
import com.prod.prodfinal.domain.repository.LeaderboardRepository
import javax.inject.Inject

class GetLeaderboardUseCase @Inject constructor(
    private val repository: LeaderboardRepository
) {
    suspend operator fun invoke(
        username: String? = null,
        minRating: Int? = null,
        maxRating: Int? = null,
        sortBy: String = "rating",
        sortDir: String = "desc",
        limit: Int = 50,
        offset: Int = 0
    ): List<LeaderboardEntry> = repository.getLeaderboard(username, minRating, maxRating, sortBy, sortDir, limit, offset)
}
