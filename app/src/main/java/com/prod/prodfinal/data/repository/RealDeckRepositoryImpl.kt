package com.prod.prodfinal.data.repository

import kotlin.OptIn
import kotlinx.coroutines.ExperimentalCoroutinesApi

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.DeckResponseDto
import com.prod.prodfinal.data.api.dto.player.UpsertDeckRequestDto
import com.prod.prodfinal.data.local.dao.DeckDao
import com.prod.prodfinal.data.local.entity.DeckEntity
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.repository.CardsRepository
import com.prod.prodfinal.domain.repository.DeckRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Network-only implementation of [DeckRepository] (no local cache).
 *
 * Deck cards are resolved by looking up each card ID in [CardsRepository.getCards] — the catalog
 * is the source of truth for card stats. A card missing from the catalog is silently dropped
 * (`mapNotNull`).
 *
 * On API error [getDecks] emits an empty list so the UI shows an empty-state rather than an error.
 * The caller should not retry automatically; the user can pull-to-refresh or navigate away.
 *
 * Mutations (`saveDeck`, `createDeck`, `deleteDeck`, `setActiveDeckId`) fire `refreshTrigger`
 * on success, which causes `sharedDecksFlow` to re-fetch from the server.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class RealDeckRepositoryImpl @Inject constructor(
    private val playerApi: PlayerApi,
    private val cardsRepository: CardsRepository,
    private val cardsRefreshTrigger: CardsRefreshTrigger,
    private val playerPreferences: PlayerPreferences,
    private val deckDao: DeckDao,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : DeckRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 0)

    private fun fetchDecks(): Flow<List<Deck>> = flow {
        val cachedDtos = apiCache.get<List<DeckResponseDto>>(ApiCache.KEY_DECKS)
        val deckDtos = if (cachedDtos != null) {
            cachedDtos
        } else {
            val result = safeApiCall(debugLogger, "RealDeckRepo") { playerApi.getDecks() }
            when (result) {
                is ApiResult.Success -> {
                    apiCache.put(ApiCache.KEY_DECKS, result.data)
                    result.data
                }
                is ApiResult.Error -> {
                    debugLogger.log("getDecks error ${result.code}: ${result.message}", "RealDeckRepo")
                    val roomDecks = deckDao.getAllDecks().first()
                    if (roomDecks.isNotEmpty()) {
                        val allCards = cardsRepository.getCards().first()
                        emit(roomDecks.map { entity ->
                            val cardIds = entity.cardIds.split(",").filter { it.isNotBlank() }
                            Deck(
                                id = entity.stringId.ifBlank { entity.id.toString() },
                                name = entity.name,
                                cards = cardIds.mapNotNull { id -> allCards.find { it.id == id } },
                                isActive = entity.isActive
                            )
                        })
                    }
                    return@flow
                }
                is ApiResult.NetworkError -> {
                    debugLogger.log("getDecks network error: ${result.throwable.message}", "RealDeckRepo")
                    val roomDecks = deckDao.getAllDecks().first()
                    if (roomDecks.isNotEmpty()) {
                        val allCards = cardsRepository.getCards().first()
                        emit(roomDecks.map { entity ->
                            val cardIds = entity.cardIds.split(",").filter { it.isNotBlank() }
                            Deck(
                                id = entity.stringId.ifBlank { entity.id.toString() },
                                name = entity.name,
                                cards = cardIds.mapNotNull { id -> allCards.find { it.id == id } },
                                isActive = entity.isActive
                            )
                        })
                    }
                    return@flow
                }
            }
        } ?: return@flow

        val allCards = cardsRepository.getCards().first()
        val decks = deckDtos.map { dto ->
            val cards = dto.cardIds.mapNotNull { id -> allCards.find { it.id == id } }
            Deck(
                id = dto.id,
                name = dto.name,
                cards = cards,
                isActive = dto.isActive
            )
        }
        deckDao.upsertAll(decks.map { DeckEntity.fromDomain(it) })
        emit(decks)
    }

    private val sharedDecksFlow: Flow<List<Deck>> = merge(
        flowOf(Unit),
        refreshTrigger,
        cardsRefreshTrigger.trigger
    ).flatMapLatest { fetchDecks() }.shareIn(
        scope = scope,
        started = SharingStarted.WhileSubscribed(60_000),
        replay = 1
    )

    override fun getDecks(): Flow<List<Deck>> = sharedDecksFlow

    override fun refresh() {
        apiCache.invalidate(ApiCache.KEY_DECKS)
        scope.launch { refreshTrigger.emit(Unit) }
    }

    override fun getDeck(id: String): Flow<Deck?> = flow {
        getDecks().collect { decks ->
            emit(decks.find { it.id == id })
        }
    }

    override fun getActiveDeck(): Flow<Deck> = flow {
        getDecks().collect { decks ->
            val active = decks.find { it.isActive }
            if (active != null) {
                emit(active)
            } else {
                val fallback = decks.firstOrNull() ?: Deck("", "", emptyList())
                if (fallback.id.isNotEmpty()) {
                    // Stale activeDeckId — update preferences to first available deck
                    playerPreferences.saveActiveDeckId(fallback.id)
                }
                emit(fallback)
            }
        }
    }

    override fun setActiveDeckId(id: String) {
        playerPreferences.saveActiveDeckId(id)
        scope.launch {
            val result = safeApiCall(debugLogger, "RealDeckRepo") {
                playerApi.activateDeck(id)
            }
            if (result is ApiResult.Error) {
                debugLogger.log("activateDeck error ${result.code}: ${result.message}", "RealDeckRepo")
            } else {
                apiCache.invalidate(ApiCache.KEY_DECKS)
                refreshTrigger.emit(Unit)
            }
        }
    }

    override fun saveDeck(id: String, name: String, cardIds: List<String>) {
        scope.launch {
            val result = safeApiCall(debugLogger, "RealDeckRepo") {
                playerApi.updateDeck(id, UpsertDeckRequestDto(name = name, cardIds = cardIds))
            }
            if (result is ApiResult.Error) {
                debugLogger.log("saveDeck error ${result.code}: ${result.message}", "RealDeckRepo")
            } else {
                apiCache.invalidate(ApiCache.KEY_DECKS)
                refreshTrigger.emit(Unit)
            }
        }
    }

    override suspend fun createDeck(name: String): String {
        val result = safeApiCall(debugLogger, "RealDeckRepo") {
            playerApi.createDeck(UpsertDeckRequestDto(name = name, cardIds = emptyList()))
        }
        return when (result) {
            is ApiResult.Success -> {
                playerPreferences.saveActiveDeckId(result.data.id)
                apiCache.invalidate(ApiCache.KEY_DECKS)
                scope.launch { refreshTrigger.emit(Unit) }
                result.data.id
            }
            is ApiResult.Error -> {
                debugLogger.log("createDeck error ${result.code}: ${result.message}", "RealDeckRepo")
                ""
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("createDeck network error: ${result.throwable.message}", "RealDeckRepo")
                ""
            }
        }
    }

    override fun deleteDeck(id: String) {
        scope.launch {
            safeApiCall(debugLogger, "RealDeckRepo") { playerApi.deleteDeck(id) }
            apiCache.invalidate(ApiCache.KEY_DECKS)
            refreshTrigger.emit(Unit)
        }
    }
}
