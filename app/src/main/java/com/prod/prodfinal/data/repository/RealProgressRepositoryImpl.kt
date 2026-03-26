package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.ProgressResponseDto
import com.prod.prodfinal.data.api.dto.player.toProgress
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Progress
import com.prod.prodfinal.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealProgressRepositoryImpl @Inject constructor(
    private val playerApi: PlayerApi,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : ProgressRepository {

    override fun getProgress(): Flow<Progress> = flow {
        val cached = apiCache.get<ProgressResponseDto>(ApiCache.KEY_PROGRESS)
        if (cached != null) {
            emit(cached.toProgress())
            return@flow
        }

        val result = safeApiCall(debugLogger, "RealProgressRepo") { playerApi.getProgress() }
        when (result) {
            is ApiResult.Success -> {
                apiCache.put(ApiCache.KEY_PROGRESS, result.data)
                emit(result.data.toProgress())
            }
            is ApiResult.Error -> {
                debugLogger.log("getProgress error ${result.code}: ${result.message}", "RealProgressRepo")
                emit(Progress(level = 1, experience = 0, experienceToNext = 100, totalMatches = 0, winRate = 0f, currentStreak = 0, achievements = emptyList()))
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getProgress network error: ${result.throwable.message}", "RealProgressRepo")
                emit(Progress(level = 1, experience = 0, experienceToNext = 100, totalMatches = 0, winRate = 0f, currentStreak = 0, achievements = emptyList()))
            }
        }
    }
}
