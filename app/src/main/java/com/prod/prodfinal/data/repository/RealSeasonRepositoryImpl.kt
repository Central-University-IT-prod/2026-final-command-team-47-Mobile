package com.prod.prodfinal.data.repository

import com.prod.prodfinal.data.api.MatchApi
import com.prod.prodfinal.data.api.SeasonApi
import com.prod.prodfinal.data.api.dto.season.CurrentSeasonResponseDto
import com.prod.prodfinal.data.mock.MockSeasonDataSource
import com.prod.prodfinal.domain.model.CurrentSeason
import com.prod.prodfinal.domain.model.SeasonLeaderboardEntry
import com.prod.prodfinal.domain.model.SeasonTask
import com.prod.prodfinal.domain.repository.SeasonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealSeasonRepositoryImpl @Inject constructor(
    private val matchApi: MatchApi,
    private val seasonApi: SeasonApi,
    private val mockSeasonDataSource: MockSeasonDataSource
) : SeasonRepository {

    private val _tasks = MutableStateFlow<List<SeasonTask>>(emptyList())

    override fun getSeasonTasks(): Flow<List<SeasonTask>> {
        // Return cached/mock immediately; callers trigger refresh via init or pull-to-refresh
        if (_tasks.value.isEmpty()) {
            // Seed with mock data so the UI never shows an empty list before first network call
            mockSeasonDataSource.getTasksSnapshot().let { _tasks.value = it }
        }
        return _tasks.asStateFlow()
    }

    override suspend fun completeTask(taskId: String): Result<Int> {
        return runCatching {
            val response = matchApi.completeSeasonTask(taskId)
            _tasks.update { current ->
                current.map { if (it.id == taskId) it.copy(isCompleted = true) else it }
            }
            response.reward
        }.recoverCatching {
            // Fallback: delegate to mock so UI at least reflects the action in-memory
            mockSeasonDataSource.completeTask(taskId).getOrThrow()
        }
    }

    suspend fun refresh() {
        runCatching {
            val season = matchApi.getCurrentSeason()
            season.tasks.map { dto ->
                SeasonTask(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    rewardCoins = dto.rewardCoins,
                    isCompleted = dto.isCompleted
                )
            }
        }.onSuccess { tasks ->
            _tasks.value = tasks
        }
        // On failure, keep existing (mock) data
    }

    override suspend fun getCurrentSeason(): CurrentSeason? = runCatching {
        val dto = seasonApi.getCurrentSeason(topSize = 50)
        dto.toDomain()
    }.getOrNull()

    private fun CurrentSeasonResponseDto.toDomain(): CurrentSeason = CurrentSeason(
        seasonId = seasonId,
        name = name,
        startsAt = startsAt,
        endsAt = endsAt,
        myPosition = myPosition,
        mySeasonRating = mySeasonRating,
        topPlayers = topPlayers.map { it.toDomain() }
    )

    private fun com.prod.prodfinal.data.api.dto.season.SeasonLeaderboardEntryDto.toDomain(): SeasonLeaderboardEntry =
        SeasonLeaderboardEntry(
            position = position,
            userId = userId,
            username = username,
            avatarUrl = avatarUrl,
            rankTitle = rankTitle,
            seasonRating = seasonRating,
            seasonWins = seasonWins,
            seasonLosses = seasonLosses
        )
}
