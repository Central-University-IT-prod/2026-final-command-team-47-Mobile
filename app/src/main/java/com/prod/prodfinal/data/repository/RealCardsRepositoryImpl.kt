package com.prod.prodfinal.data.repository

import kotlin.OptIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.data.api.CardsCatalogApi
import com.prod.prodfinal.data.api.dto.catalog.CardResponseDto
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.local.dao.CardDao
import com.prod.prodfinal.data.local.entity.CardEntity
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.repository.CardsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.shareIn
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Network-first implementation of [CardsRepository] with Room cache fallback.
 *
 * Strategy:
 * 1. Fetch the full catalog from port 8083 (`CardsCatalogApi`).
 * 2. Fetch the player's owned card IDs from port 8082 (`PlayerApi`).
 * 3. Merge: every catalog card gets `isLocked = id !in ownedIds`.
 * 4. Upsert the merged list into Room (`CardDao`) for offline use.
 * 5. On any catalog-fetch error, emit the last Room snapshot (if non-empty).
 *
 * [getCards] is backed by a `shareIn(WhileSubscribed(5_000), replay=1)` flow — a single network
 * request is shared across all active collectors and kept alive for 5 s after the last collector
 * unsubscribes (avoids redundant fetches during screen transitions).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class RealCardsRepositoryImpl @Inject constructor(
    private val cardsCatalogApi: CardsCatalogApi,
    private val playerApi: PlayerApi,
    private val cardDao: CardDao,
    private val cardsRefreshTrigger: CardsRefreshTrigger,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : CardsRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun fetchCards(): Flow<List<Card>> = flow {
        var catalogCards: List<CardResponseDto>? = apiCache.get(ApiCache.KEY_CATALOG)
        if (catalogCards == null) {
            val catalogResult = safeApiCall(debugLogger, "RealCardsRepo") {
                cardsCatalogApi.getCards(limit = 100)
            }
            when (catalogResult) {
                is ApiResult.Success -> {
                    catalogCards = catalogResult.data
                    apiCache.put(ApiCache.KEY_CATALOG, catalogResult.data)
                }
                is ApiResult.Error -> {
                    debugLogger.log("getCards error ${catalogResult.code}: ${catalogResult.message}", "RealCardsRepo")
                    val cached = cardDao.getAllCards().first()
                    if (cached.isNotEmpty()) emit(cached.map { it.toDomain() })
                    return@flow
                }
                is ApiResult.NetworkError -> {
                    debugLogger.log("getCards network error: ${catalogResult.throwable.message}", "RealCardsRepo")
                    val cached = cardDao.getAllCards().first()
                    if (cached.isNotEmpty()) emit(cached.map { it.toDomain() })
                    return@flow
                }
            }
        }

        var ownedCardIds = emptySet<String>()
        val cachedPlayerCards = apiCache.get<List<CardResponseDto>>(ApiCache.KEY_PLAYER_CARDS)
        if (cachedPlayerCards != null) {
            ownedCardIds = cachedPlayerCards.map { it.id }.toSet()
        } else {
            val playerCardsResult = safeApiCall(debugLogger, "RealCardsRepo") {
                playerApi.getPlayerCards()
            }
            ownedCardIds = when (playerCardsResult) {
                is ApiResult.Success -> {
                    apiCache.put(ApiCache.KEY_PLAYER_CARDS, playerCardsResult.data)
                    playerCardsResult.data.map { it.id }.toSet()
                }
                else -> emptySet()
            }
        }

        val catalog = catalogCards!!
        val merged = catalog.map { it.toDomain(isLocked = true) }.map { card ->
            card.copy(isLocked = card.id !in ownedCardIds)
        }
        val entities = merged.map { CardEntity.fromDomain(it) }
        cardDao.upsertAll(entities)
        emit(merged)
    }

    override fun getCards(): Flow<List<Card>> = merge(
        flowOf(Unit),
        cardsRefreshTrigger.trigger
    ).flatMapLatest { fetchCards() }.shareIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(60_000),
        replay = 1
    )

    override fun getCardById(id: String): Flow<Card> = flow {
        val catalogResult = safeApiCall(debugLogger, "RealCardsRepo") {
            cardsCatalogApi.getCardById(id)
        }
        when (catalogResult) {
            is ApiResult.Success -> emit(catalogResult.data.toDomain())
            else -> {
                val cached = cardDao.getAllCards().first().find { it.id == id }
                if (cached != null) emit(cached.toDomain())
            }
        }
    }
}
