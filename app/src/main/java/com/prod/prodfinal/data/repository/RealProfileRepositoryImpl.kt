package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.ProgressResponseDto
import com.prod.prodfinal.data.api.dto.player.toPlayer
import com.prod.prodfinal.data.local.dao.PlayerDao
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.data.local.entity.PlayerEntity
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealProfileRepositoryImpl @Inject constructor(
    private val playerApi: PlayerApi,
    private val authSessionDataStore: AuthSessionDataStore,
    private val playerDao: PlayerDao,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : ProfileRepository {

    override suspend fun deleteAccount(): Result<Unit> {
        val result = safeApiCall(debugLogger, "RealProfileRepo") { playerApi.deleteCurrentUser() }
        return when (result) {
            is ApiResult.Success -> {
                authSessionDataStore.clearSession()
                apiCache.invalidateAll()
                Result.success(Unit)
            }
            is ApiResult.Error -> Result.failure(Exception(result.message))
            is ApiResult.NetworkError -> Result.failure(result.throwable)
        }
    }

    override fun getProfile(): Flow<Player> = flow {
        val session = authSessionDataStore.sessionFlow.first()
        if (session == null) {
            emit(placeholderPlayer())
            return@flow
        }

        val cached = apiCache.get<ProgressResponseDto>(ApiCache.KEY_PROGRESS)
        if (cached != null) {
            emit(cached.toPlayer())
            return@flow
        }

        val result = safeApiCall(debugLogger, "RealProfileRepo") { playerApi.getProgress() }
        when (result) {
            is ApiResult.Success -> {
                apiCache.put(ApiCache.KEY_PROGRESS, result.data)
                val player = result.data.toPlayer()
                playerDao.upsertPlayer(PlayerEntity.fromDomain(player))
                emit(player)
            }
            is ApiResult.Error, is ApiResult.NetworkError -> {
                debugLogger.log("getProfile error: ${(result as? ApiResult.Error)?.message ?: (result as? ApiResult.NetworkError)?.throwable?.message}", "RealProfileRepo")
                val roomPlayer = playerDao.getPlayer().first()
                if (roomPlayer != null) emit(roomPlayer.toDomain())
                else emit(placeholderPlayer())
            }
        }
    }

    private fun placeholderPlayer() = Player(
        id = "",
        username = "Игрок",
        phone = "",
        avatarUrl = "",
        status = "ACTIVE",
        rating = 0,
        level = 1,
        experience = 0,
        wins = 0,
        losses = 0,
        coins = 0,
        rank = 1,
        rankTitle = "Бронза",
        matchesPlayed = 0,
        winRate = 0f,
        totalCards = 0
    )

    private fun getRankByRating(rating: Int): Int = when {
        rating >= 2000 -> 5
        rating >= 1600 -> 4
        rating >= 1200 -> 3
        rating >= 800 -> 2
        else -> 1
    }

    private fun getRankTitle(rating: Int): String = when {
        rating >= 2000 -> "Легенда"
        rating >= 1600 -> "Алмаз"
        rating >= 1200 -> "Золото"
        rating >= 800 -> "Серебро"
        else -> "Бронза"
    }
}
