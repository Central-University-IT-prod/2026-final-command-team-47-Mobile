package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.data.mock.MockMatchDataSource
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.model.MatchResultData
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.repository.MatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private const val FALLBACK_WIN_RATING_CHANGE = 25
private const val FALLBACK_LOSS_RATING_CHANGE = -15
private const val FALLBACK_WIN_COINS = 100
private const val FALLBACK_LOSS_COINS = 20

/**
 * Decorator over [RealMatchRepositoryImpl] that routes vs-bot matches to [MockMatchDataSource]
 * when [PlayerPreferences.useLocalBot] is true. Used for testing the local bot logic in-app.
 */
@Singleton
class LocalBotMatchRepository @Inject constructor(
    private val real: RealMatchRepositoryImpl,
    private val mock: MockMatchDataSource,
    private val playerPreferences: PlayerPreferences
) : MatchRepository {

    private val _useLocalBot = MutableStateFlow(false)

    override fun startMatch(
        playerHand: List<Card>,
        matchMode: MatchMode,
        vsBot: Boolean,
        difficulty: String?,
        friendId: String?
    ): Flow<MatchState> = flow {
        val useLocal = playerPreferences.useLocalBot()
        _useLocalBot.value = useLocal && vsBot
        mock.resetMatch()
        real.resetMatch()
        if (_useLocalBot.value) {
            mock.startMatch(playerHand).collect { emit(it) }
        } else {
            real.startMatch(playerHand, matchMode, vsBot, difficulty, friendId).collect { emit(it) }
        }
    }

    override fun resumeMatch(matchId: String): Flow<MatchState> {
        if (_useLocalBot.value) return emptyFlow()
        return real.resumeMatch(matchId)
    }

    override suspend fun startBotMatch(playerHand: List<Card>) {
        if (playerPreferences.useLocalBot()) {
            _useLocalBot.value = true
            mock.resetMatch()
            real.resetMatch()
            mock.startMatch(playerHand).first()
        } else {
            real.startBotMatch(playerHand)
        }
    }

    override suspend fun makeMove(cardId: String, row: Int, col: Int, playerCards: List<Card>): MatchState {
        return if (_useLocalBot.value) mock.makeMove(cardId, row, col, playerCards)
        else real.makeMove(cardId, row, col, playerCards)
    }

    override suspend fun makeBotMove(state: MatchState): MatchState {
        return if (_useLocalBot.value) mock.makeBotMove(state)
        else real.makeBotMove(state)
    }

    override suspend fun refreshMatchState(): MatchState? {
        return if (_useLocalBot.value) mock.getMatchState().first()
        else real.refreshMatchState()
    }

    override fun getMatchState(): Flow<MatchState?> {
        return if (_useLocalBot.value) mock.getMatchState()
        else real.getMatchState()
    }

    override suspend fun cancelMatchmaking() = real.cancelMatchmaking()

    override suspend fun resetMatch() {
        _useLocalBot.value = false
        mock.resetMatch()
        real.resetMatch()
    }

    override suspend fun persistMatchResult(isWin: Boolean): MatchResultData {
        val result = if (_useLocalBot.value) {
            val change = if (isWin) FALLBACK_WIN_RATING_CHANGE else FALLBACK_LOSS_RATING_CHANGE
            val coins = if (isWin) FALLBACK_WIN_COINS else FALLBACK_LOSS_COINS
            val newRating = maxOf(0, playerPreferences.getRating() + change)
            playerPreferences.saveRating(newRating)
            playerPreferences.clearLastMatchId()
            MatchResultData(newRating = newRating, ratingChange = change, coinsEarned = coins)
        } else {
            real.persistMatchResult(isWin)
        }
        _useLocalBot.value = false
        mock.resetMatch()
        return result
    }
}
