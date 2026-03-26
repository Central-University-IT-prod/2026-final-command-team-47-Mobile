package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.LeaderboardEntryDto
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.LeaderboardEntry
import com.prod.prodfinal.domain.repository.LeaderboardRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealLeaderboardRepositoryImpl @Inject constructor(
    private val playerApi: PlayerApi,
    private val debugLogger: DebugLogger
) : LeaderboardRepository {

    override suspend fun getLeaderboard(
        username: String?,
        minRating: Int?,
        maxRating: Int?,
        sortBy: String,
        sortDir: String,
        limit: Int,
        offset: Int
    ): List<LeaderboardEntry> {
        val result = safeApiCall(debugLogger, "LeaderboardRepo") {
            playerApi.getLeaderboard(
                username = username,
                minRating = minRating,
                maxRating = maxRating,
                sortBy = sortBy.uppercase(),
                sortDir = sortDir.uppercase(),
                limit = limit,
                offset = offset
            )
        }
        return when (result) {
            is ApiResult.Success -> result.data.items.map { it.toDomain() }
            is ApiResult.Error -> {
                debugLogger.log("getLeaderboard error ${result.code}: ${result.message}", "LeaderboardRepo")
                emptyList()
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getLeaderboard network error: ${result.throwable.message}", "LeaderboardRepo")
                emptyList()
            }
        }
    }
}

private fun LeaderboardEntryDto.toDomain(): LeaderboardEntry = LeaderboardEntry(
    position = position,
    userId = userId,
    username = username,
    avatarUrl = avatarUrl,
    rankTitle = rankTitle,
    rating = rating,
    wins = wins,
    losses = losses,
    winRate = winRate,
    matchesPlayed = matchesPlayed,
    level = level ?: 1,
    coins = coins ?: 0
)
