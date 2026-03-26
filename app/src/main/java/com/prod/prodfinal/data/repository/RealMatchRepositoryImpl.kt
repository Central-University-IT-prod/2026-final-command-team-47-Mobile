package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.network.ApiConstants
import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiResult
import com.prod.prodfinal.core.network.safeApiCall
import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.core.util.ErrorMapper
import com.prod.prodfinal.data.api.MatchApi
import com.prod.prodfinal.data.api.dto.MakeMoveRequestDto
import com.prod.prodfinal.data.api.dto.MatchFindRequestDto
import com.prod.prodfinal.data.api.dto.PersistMatchResultRequestDto
import com.prod.prodfinal.data.api.dto.toDomain
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.model.MatchResultData
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.CardsRepository
import com.prod.prodfinal.domain.repository.DeckRepository
import com.prod.prodfinal.domain.model.MatchStatus
import com.prod.prodfinal.domain.repository.MatchRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val FALLBACK_WIN_RATING_CHANGE = 25
private const val FALLBACK_LOSS_RATING_CHANGE = -15
private const val FALLBACK_WIN_COINS = 100
private const val FALLBACK_LOSS_COINS = 20

/**
 * Production implementation of [MatchRepository] backed by the match service (port 8080).
 *
 * ## PvP match lifecycle
 * 1. **startMatch**: pre-warms the card catalog so [cardLookup] is ready before polling starts.
 * 2. **findMatch**: sends the player's deck to the server. If the response includes a `matchId`
 *    the player was immediately paired; otherwise they are queued.
 * 3. **Queue polling** (when queued): polls `getActiveMatches` every [ApiConstants.MATCH_POLL_INTERVAL_MS]
 *    until a match appears for this player's `userId`.
 * 4. **Match polling**: polls `getMatch` until `status == FINISHED`. Both polling loops use
 *    exponential backoff on errors: delay doubles after each consecutive failure (cap 30 s).
 *    After **5 consecutive errors** the flow throws and the caller shows an error to the user.
 *
 * ## Bot detection
 * Bot matches are identified by `MatchState.opponentName == "BotPlayer"`. All bot-specific
 * behaviour (move delegation, `isBotThinking` guard) keys off this field.
 *
 * ## makeMove — HTTP 400 handling
 * A 400 response means the server rejected the move as invalid (e.g. position already occupied,
 * out of turn). Rather than propagating an error the implementation re-fetches the current match
 * state so the client stays in sync with the server's authoritative board.
 */
@Singleton
class RealMatchRepositoryImpl @Inject constructor(
    private val matchApi: MatchApi,
    private val playerPreferences: PlayerPreferences,
    private val authSessionDataStore: AuthSessionDataStore,
    private val cardsRepository: CardsRepository,
    private val deckRepository: DeckRepository,
    private val apiCache: ApiCache,
    private val debugLogger: DebugLogger
) : MatchRepository {

    private val _matchState = MutableStateFlow<MatchState?>(null)

    /** Initial deck for current match; used to compute playerHand from API response. */
    private var playerDeckForMatch: List<Card> = emptyList()

    /** Lookup card stats from catalog (8083) so board cards have correct values. */
    private var cardLookup: (String) -> Card? = { _ -> null }

    override fun startMatch(
        playerHand: List<Card>,
        matchMode: MatchMode,
        vsBot: Boolean,
        difficulty: String?,
        friendId: String?
    ): Flow<MatchState> = flow {
        playerDeckForMatch = playerHand
        val catalog = cardsRepository.getCards().first()
        cardLookup = { id -> catalog.find { it.id == id } }
        val authUserId = authSessionDataStore.getSessionSync()?.userId
            ?: throw IllegalStateException("Для PvP необходимо войти в аккаунт.")

        val apiGameMode = when {
            friendId != null -> "FRIEND"
            vsBot || matchMode == MatchMode.VS_BOT -> "BOT"
            else -> "MATCHMAKING"
        }
        val modifiers = matchMode.modifierValue?.let { listOf(it) } ?: emptyList()
        val startWithBot = vsBot || matchMode == MatchMode.VS_BOT
        val findResult = safeApiCall(debugLogger, "RealMatchRepo") {
            matchApi.findMatch(
                MatchFindRequestDto(
                    gameMode = apiGameMode,
                    friendId = friendId,
                    startWithBot = startWithBot,
                    modifiers = modifiers,
                    difficulty = if (startWithBot) difficulty else null
                )
            )
        }

        when (findResult) {
            is ApiResult.Success -> {
                var matchId = findResult.data.matchId
                if (matchId == null) {
                    debugLogger.log(
                        message = "startMatch: In queue (matchId=null). Polling getActiveMatches until match found.",
                        tag = "RealMatchRepo"
                    )
                    var queuePollDelay = ApiConstants.MATCH_POLL_INTERVAL_MS
                    var consecutiveErrors = 0
                    while (true) {
                        delay(queuePollDelay)
                        val activeResult = safeApiCall(debugLogger, "RealMatchRepo") {
                            matchApi.getActiveMatches()
                        }
                        when (activeResult) {
                            is ApiResult.Success -> {
                                val matches = activeResult.data
                                matchId = matches.firstOrNull { m ->
                                    m.player1Id == authUserId || m.player2Id == authUserId
                                }?.id
                                if (matchId != null) {
                                    consecutiveErrors = 0
                                    break
                                }
                                queuePollDelay = ApiConstants.MATCH_POLL_INTERVAL_MS
                            }
                            is ApiResult.Error -> {
                                consecutiveErrors++
                                queuePollDelay = (ApiConstants.MATCH_POLL_INTERVAL_MS * (1L shl consecutiveErrors.coerceAtMost(4)))
                                    .coerceAtMost(30_000L)
                                debugLogger.log("Queue poll error #$consecutiveErrors (HTTP ${activeResult.code}), retry in ${queuePollDelay}ms", "RealMatchRepo")
                                if (consecutiveErrors >= 5) {
                                    throw IllegalStateException("Не удалось найти соперника. Попробуйте позже.")
                                }
                            }
                            is ApiResult.NetworkError -> {
                                consecutiveErrors++
                                queuePollDelay = (ApiConstants.MATCH_POLL_INTERVAL_MS * (1L shl consecutiveErrors.coerceAtMost(4)))
                                    .coerceAtMost(30_000L)
                                debugLogger.log("Queue poll network error #$consecutiveErrors, retry in ${queuePollDelay}ms", "RealMatchRepo")
                                if (consecutiveErrors >= 5) {
                                    throw IllegalStateException("Проверьте подключение к интернету.")
                                }
                            }
                        }
                    }
                }
                playerPreferences.saveLastMatchId(matchId!!)
                // Poll match state with exponential backoff on errors
                var retryDelay = ApiConstants.MATCH_POLL_INTERVAL_MS
                var consecutiveErrors = 0
                while (true) {
                    delay(retryDelay)
                    val pollResult = safeApiCall(debugLogger, "RealMatchRepo") {
                        matchApi.getMatch(matchId)
                    }
                    when (pollResult) {
                        is ApiResult.Success -> {
                            consecutiveErrors = 0
                            retryDelay = ApiConstants.MATCH_POLL_INTERVAL_MS
                            // Refetch deck each poll so playerHand matches backend after mock toggle
                            val deck = deckRepository.getActiveDeck().first().cards.take(5)
                            val catalog = cardsRepository.getCards().first()
                            val lookup = { id: String -> catalog.find { it.id == id } }
                            val state = pollResult.data.toDomain(authUserId, lookup, deck)
                            _matchState.value = state
                            emit(state)
                            if (state.status == MatchStatus.FINISHED) break
                        }
                        is ApiResult.Error -> {
                            consecutiveErrors++
                            retryDelay = (ApiConstants.MATCH_POLL_INTERVAL_MS * (1L shl consecutiveErrors.coerceAtMost(4)))
                                .coerceAtMost(30_000L)
                            debugLogger.log("Poll error #$consecutiveErrors (HTTP ${pollResult.code}), retry in ${retryDelay}ms", "RealMatchRepo")
                            if (consecutiveErrors >= 5) {
                                throw IllegalStateException("Ошибка соединения с сервером. Попробуйте позже.")
                            }
                        }
                        is ApiResult.NetworkError -> {
                            consecutiveErrors++
                            retryDelay = (ApiConstants.MATCH_POLL_INTERVAL_MS * (1L shl consecutiveErrors.coerceAtMost(4)))
                                .coerceAtMost(30_000L)
                            debugLogger.log("Poll error #$consecutiveErrors (network: ${pollResult.throwable.message}), retry in ${retryDelay}ms", "RealMatchRepo")
                            if (consecutiveErrors >= 5) {
                                throw IllegalStateException("Проверьте подключение к интернету.")
                            }
                        }
                    }
                }
            }
            is ApiResult.Error -> {
                debugLogger.log("findMatch error ${findResult.code}: ${findResult.message}", "RealMatchRepo")
                throw IllegalStateException(findResult.message.take(100).ifBlank { "Ошибка поиска матча" })
            }
            is ApiResult.NetworkError -> {
                debugLogger.log("findMatch network error: ${findResult.throwable.message}", "RealMatchRepo")
                throw IllegalStateException("Проверьте подключение к интернету.")
            }
        }
    }.flowOn(Dispatchers.IO)

    override fun resumeMatch(matchId: String): Flow<MatchState> = flow {
        val authUserId = authSessionDataStore.getSessionSync()?.userId
            ?: throw IllegalStateException("Для PvP необходимо войти в аккаунт.")
        val playerHand = deckRepository.getActiveDeck().first().cards.take(5)
        if (playerHand.isEmpty()) {
            debugLogger.log("resumeMatch: active deck empty, cannot resume", "RealMatchRepo")
            return@flow
        }
        playerDeckForMatch = playerHand
        val catalog = cardsRepository.getCards().first()
        cardLookup = { id -> catalog.find { it.id == id } }

        var retryDelay = ApiConstants.MATCH_POLL_INTERVAL_MS
        var consecutiveErrors = 0
        while (true) {
            val pollResult = safeApiCall(debugLogger, "RealMatchRepo") {
                matchApi.getMatch(matchId)
            }
            when (pollResult) {
                is ApiResult.Success -> {
                    consecutiveErrors = 0
                    retryDelay = ApiConstants.MATCH_POLL_INTERVAL_MS
                    // Refetch deck each poll so playerHand matches backend after mock toggle
                    val deck = deckRepository.getActiveDeck().first().cards.take(5)
                    val catalog = cardsRepository.getCards().first()
                    val lookup = { id: String -> catalog.find { it.id == id } }
                    val state = pollResult.data.toDomain(authUserId, lookup, deck)
                    _matchState.value = state
                    emit(state)
                    if (state.status == MatchStatus.FINISHED) break
                }
                is ApiResult.Error -> {
                    if (pollResult.code == 404) {
                        // Match finished and archived — clear lastMatchId so next app open won't retry
                        debugLogger.log("resumeMatch 404: match not found (finished/archived), clearing lastMatchId", "RealMatchRepo")
                        playerPreferences.clearLastMatchId()
                        return@flow
                    }
                    debugLogger.log("resumeMatch error ${pollResult.code}: ${pollResult.message}", "RealMatchRepo")
                    consecutiveErrors++
                    retryDelay = (ApiConstants.MATCH_POLL_INTERVAL_MS * (1L shl consecutiveErrors.coerceAtMost(4)))
                        .coerceAtMost(30_000L)
                    if (consecutiveErrors >= 5) return@flow
                }
                is ApiResult.NetworkError -> {
                    debugLogger.log("resumeMatch network error: ${pollResult.throwable.message}", "RealMatchRepo")
                    consecutiveErrors++
                    retryDelay = (ApiConstants.MATCH_POLL_INTERVAL_MS * (1L shl consecutiveErrors.coerceAtMost(4)))
                        .coerceAtMost(30_000L)
                    if (consecutiveErrors >= 5) return@flow
                }
            }
            delay(retryDelay)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun startBotMatch(playerHand: List<Card>) {
        throw UnsupportedOperationException("Bot matches are handled by the backend. Use findMatch with vsBot mode.")
    }

    override suspend fun makeMove(cardId: String, row: Int, col: Int, playerCards: List<Card>): MatchState {
        val current = _matchState.value
            ?: throw IllegalStateException("Нет активного матча.")
        val matchIdRaw = current.matchIdRaw
        val authUserId = authSessionDataStore.getSessionSync()?.userId
            ?: throw IllegalStateException("Для хода необходимо войти в аккаунт.")
        val result = safeApiCall(debugLogger, "RealMatchRepo") {
            matchApi.makeMove(
                matchId = matchIdRaw,
                request = MakeMoveRequestDto(
                    moveId = UUID.randomUUID().toString(),
                    cardId = cardId,
                    position = row * 3 + col
                )
            )
        }
        return when (result) {
            is ApiResult.Success -> {
                val deck = deckRepository.getActiveDeck().first().cards.take(5)
                val catalog = cardsRepository.getCards().first()
                val lookup = { id: String -> catalog.find { it.id == id } }
                val state = result.data.toDomain(authUserId, lookup, deck)
                _matchState.value = state
                state
            }
            is ApiResult.Error -> {
                if (result.code == 400) {
                    debugLogger.log("makeMove 400 (INVALID_MOVE) — syncing state from server", "RealMatchRepo")
                    val fresh = safeApiCall(debugLogger, "RealMatchRepo") {
                        matchApi.getMatch(matchIdRaw)
                    }
                    when (fresh) {
                        is ApiResult.Success -> {
                            val deck = deckRepository.getActiveDeck().first().cards.take(5)
                            val catalog = cardsRepository.getCards().first()
                            val lookup = { id: String -> catalog.find { it.id == id } }
                            val state = fresh.data.toDomain(authUserId, lookup, deck)
                            _matchState.value = state
                            return state
                        }
                        else -> throw IllegalStateException(result.message)
                    }
                } else throw IllegalStateException(result.message)
            }
            is ApiResult.NetworkError -> throw IllegalStateException(
                ErrorMapper.mapNetworkError(result.throwable)
            )
        }
    }

    override suspend fun makeBotMove(state: MatchState): MatchState {
        // Bot moves are handled by the backend; for PvP the server drives the opponent.
        return state
    }

    override suspend fun refreshMatchState(): MatchState? {
        val current = _matchState.value ?: return null
        val authUserId = authSessionDataStore.getSessionSync()?.userId ?: return null
        val result = safeApiCall(debugLogger, "RealMatchRepo") {
            matchApi.getMatch(current.matchIdRaw)
        }
        return when (result) {
            is ApiResult.Success -> {
                val deck = deckRepository.getActiveDeck().first().cards.take(5)
                val catalog = cardsRepository.getCards().first()
                val lookup = { id: String -> catalog.find { it.id == id } }
                val state = result.data.toDomain(authUserId, lookup, deck)
                _matchState.value = state
                state
            }
            else -> null
        }
    }

    override fun getMatchState(): Flow<MatchState?> = _matchState.asStateFlow()

    override suspend fun persistMatchResult(isWin: Boolean): MatchResultData {
        val matchId = playerPreferences.getLastMatchId()
        val authUserId = authSessionDataStore.getSessionSync()?.userId
        val result = if (matchId != null && authUserId != null) {
            val apiResult = safeApiCall(debugLogger, "RealMatchRepo") {
                matchApi.persistMatchResult(
                    matchId = matchId,
                    request = PersistMatchResultRequestDto(playerId = authUserId)
                )
            }
            when (apiResult) {
                is ApiResult.Success -> MatchResultData(
                    newRating = apiResult.data.newRating,
                    ratingChange = apiResult.data.ratingChange,
                    coinsEarned = apiResult.data.coinsEarned
                )
                else -> buildFallbackResult(isWin)
            }
        } else {
            buildFallbackResult(isWin)
        }
        playerPreferences.saveRating(result.newRating)
        playerPreferences.clearLastMatchId()
        apiCache.invalidate(ApiCache.KEY_PROGRESS)
        return result
    }

    private fun buildFallbackResult(isWin: Boolean): MatchResultData {
        val ratingChange = if (isWin) FALLBACK_WIN_RATING_CHANGE else FALLBACK_LOSS_RATING_CHANGE
        val coins = if (isWin) FALLBACK_WIN_COINS else FALLBACK_LOSS_COINS
        val newRating = maxOf(0, playerPreferences.getRating() + ratingChange)
        return MatchResultData(newRating = newRating, ratingChange = ratingChange, coinsEarned = coins)
    }

    override suspend fun cancelMatchmaking() {
        try {
            matchApi.cancelMatchmaking()
        } catch (e: Exception) {
            debugLogger.log("cancelMatchmaking error: ${e.message}", "RealMatchRepo")
        }
    }

    override suspend fun resetMatch() {
        playerDeckForMatch = emptyList()
        val matchIdRaw = _matchState.value?.matchIdRaw
        val authUserId = authSessionDataStore.getSessionSync()?.userId
        if (matchIdRaw != null && authUserId != null) {
            try {
                matchApi.cancelMatch(matchIdRaw, authUserId)
            } catch (e: Exception) {
                debugLogger.log("cancelMatch error: ${e.message}", "RealMatchRepo")
            }
        }
        _matchState.value = null
    }
}
