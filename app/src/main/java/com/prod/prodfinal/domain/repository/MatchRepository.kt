package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.model.MatchResultData
import com.prod.prodfinal.domain.model.MatchState
import kotlinx.coroutines.flow.Flow

interface MatchRepository {

    /**
     * Starts a match and returns a [Flow] that emits [MatchState] updates until the match finishes.
     *
     * Internally: calls `findMatch`, then polls `getActiveMatches` (if queued), then polls
     * `getMatch` every ~2 s with exponential backoff on errors (doubles each failure, cap 30 s).
     * After 5 consecutive poll errors the flow falls back to a local bot match and completes.
     *
     * The flow runs on [kotlinx.coroutines.Dispatchers.IO] and does not complete until
     * [MatchState.status] == `FINISHED` or the bot-fallback path is taken.
     *
     * @param playerHand The 5 cards the player brings to the match (from their active deck).
     * @param matchMode Game mode for rules (normal, combo, elemental).
     * @param vsBot When true, requests a bot opponent; gameMode is still used for match rules.
     * @param difficulty Bot difficulty (easy, normal, hard); used when vsBot is true.
     */
    fun startMatch(
        playerHand: List<Card>,
        matchMode: MatchMode,
        vsBot: Boolean = false,
        difficulty: String? = null,
        friendId: String? = null
    ): Flow<MatchState>

    /**
     * Resumes a match after app restart; fetches state from the API and polls until finished.
     *
     * Used by [MatchViewModel] when `observeMatchState` returns null but a `lastMatchId` is
     * persisted in [com.prod.prodfinal.core.preferences.PlayerPreferences].
     *
     * Emits nothing and returns if the active deck is empty (cannot reconstruct player hand).
     *
     * @param matchId Raw UUID string of the match to resume (from `PlayerPreferences.lastMatchId`).
     */
    fun resumeMatch(matchId: String): Flow<MatchState>

    /**
     * Immediately starts a local bot match and updates the internal state without emitting
     * to [startMatch]'s flow. Called by [MatchViewModel] when the search times out.
     */
    suspend fun startBotMatch(playerHand: List<Card>)

    /**
     * Applies the player's card placement and returns the updated [MatchState].
     *
     * For bot matches: delegates to the local [com.prod.prodfinal.data.mock.BotMatchDataSource].
     * For PvP matches: calls `MatchApi.makeMove`; on HTTP 400 (INVALID_MOVE) re-fetches the
     * current match state from the server to stay in sync.
     *
     * @throws IllegalStateException if there is no active match or the session is missing.
     */
    suspend fun makeMove(cardId: String, row: Int, col: Int, playerCards: List<Card>): MatchState

    /**
     * Triggers the bot's response move. Returns the same [state] unchanged for PvP matches —
     * bot moves do not apply in PvP; the server drives the opponent.
     */
    suspend fun makeBotMove(state: MatchState): MatchState

    /**
     * One-shot refresh of current match state from server.
     * Updates internal state and returns it. Use before makeMove in PvP to reduce stale-state 400s.
     * @return Refreshed [MatchState] or null if no active match.
     */
    suspend fun refreshMatchState(): MatchState?

    /** Returns a hot [Flow] of the current [MatchState], or null when no match is active. */
    fun getMatchState(): Flow<MatchState?>

    /**
     * Removes player from matchmaking queue (DELETE /api/v1/matches/matchmaking).
     * Call when user cancels search before match is found.
     */
    suspend fun cancelMatchmaking()

    /**
     * Cancels the active PvP match on the server (fire-and-forget) and clears local state.
     * Safe to call when no match is active.
     */
    suspend fun resetMatch()

    /**
     * Persists match outcome to the backend, updates the locally cached rating, and clears
     * the saved `lastMatchId`.
     *
     * Falls back to a locally computed result (±25/−15 rating, 100/20 coins) if the API
     * call fails or no `lastMatchId` is available (bot match).
     *
     * @param isWin True when the player won; used for the fallback calculation only.
     * @return [MatchResultData] with the authoritative (or fallback) rating change and coins.
     */
    suspend fun persistMatchResult(isWin: Boolean): MatchResultData
}
