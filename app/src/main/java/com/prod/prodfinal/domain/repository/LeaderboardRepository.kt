package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.LeaderboardEntry

interface LeaderboardRepository {
    suspend fun getLeaderboard(
        username: String? = null,
        minRating: Int? = null,
        maxRating: Int? = null,
        sortBy: String = "rating",
        sortDir: String = "desc",
        limit: Int = 50,
        offset: Int = 0
    ): List<LeaderboardEntry>
}
