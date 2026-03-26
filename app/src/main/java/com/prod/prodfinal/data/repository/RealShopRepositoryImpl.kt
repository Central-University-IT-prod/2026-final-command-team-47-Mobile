package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.ShopApi
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.repository.ShopRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealShopRepositoryImpl @Inject constructor(
    private val shopApi: ShopApi,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : ShopRepository {

    override fun getBoosterPacks(): Flow<List<BoosterPack>> = flow {
        val result = safeApiCall(debugLogger, "RealShopRepo") { shopApi.getStorefront() }
        when (result) {
            is ApiResult.Success -> emit(result.data.map { it.toBoosterPack() })
            is ApiResult.Error -> {
                debugLogger.log("getStorefront error ${result.code}: ${result.message}", "RealShopRepo")
                emit(emptyList())
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("getStorefront network error: ${result.throwable.message}", "RealShopRepo")
                emit(emptyList())
            }
        }
    }

    override suspend fun purchaseBooster(packId: String): Result<List<Card>> {
        val requestId = UUID.randomUUID().toString()
        val result = safeApiCall(debugLogger, "RealShopRepo") {
            shopApi.purchaseBooster(boosterId = packId, requestId = requestId)
        }
        return when (result) {
            is ApiResult.Success -> {
                apiCache.invalidate(ApiCache.KEY_PROGRESS)
                apiCache.invalidate(ApiCache.KEY_PLAYER_CARDS)
                Result.success(result.data.grantedCards.map { it.toCard() })
            }
            is ApiResult.Error -> Result.failure(
                Exception(when (result.code) {
                    400 -> result.message.takeIf { it.isNotBlank() }
                        ?: "Недостаточно монет или ошибка валидации"
                    409 -> result.message.takeIf { it.isNotBlank() }
                        ?: "Покупка уже обработана"
                    503 -> result.message.takeIf { it.isNotBlank() }
                        ?: "Сервис временно недоступен"
                    else -> result.message
                })
            )
            is ApiResult.NetworkError -> Result.failure(result.throwable)
        }
    }
}
