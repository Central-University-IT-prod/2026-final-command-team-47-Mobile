package com.prod.prodfinal.core.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists lightweight player-identity and session scalars in SharedPreferences.
 *
 * This class is intentionally separate from [com.prod.prodfinal.data.local.datasource.AuthSessionDataStore]
 * (which holds JWT tokens). The values here are either derived client-side (UUID) or cached
 * from the server for offline display (rating).
 */
@Singleton
class PlayerPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("player_prefs", Context.MODE_PRIVATE)

    /**
     * Returns the player's UUID, generating and persisting one on first call.
     * Used as the anonymous player identity before the player creates an account.
     */
    fun getPlayerId(): String {
        return prefs.getString("player_id", null) ?: generateAndSavePlayerId()
    }

    fun savePlayerId(id: String) {
        prefs.edit().putString("player_id", id).apply()
    }

    private fun generateAndSavePlayerId(): String {
        val id = UUID.randomUUID().toString()
        prefs.edit().putString("player_id", id).apply()
        return id
    }

    /**
     * Returns the ID of the currently selected deck. Defaults to `"1"` (the server-assigned ID
     * of the starter deck created for every new account). If the player deletes deck "1", this
     * default becomes stale — [DeckRepository.getActiveDeck] handles that by falling back to
     * `decks.firstOrNull()`.
     */
    fun getActiveDeckId(): String = prefs.getString("active_deck_id", "1") ?: "1"
    fun saveActiveDeckId(id: String) = prefs.edit().putString("active_deck_id", id).apply()

    /**
     * Locally cached MMR. Starts at 1000 (server default for new accounts).
     * Updated optimistically after each match via [MatchRepository.persistMatchResult].
     */
    fun getRating(): Int = prefs.getInt("rating", 1000)
    fun saveRating(rating: Int) = prefs.edit().putInt("rating", rating).apply()

    /**
     * ID of the last PvP match that was found, used to resume a match after app restart.
     * Saved by [MatchRepository.startMatch] when a match ID is received; cleared by
     * [MatchRepository.resetMatch] and [MatchRepository.persistMatchResult].
     */
    fun getLastMatchId(): String? = prefs.getString("last_match_id", null)
    fun saveLastMatchId(matchId: String) = prefs.edit().putString("last_match_id", matchId).apply()
    fun clearLastMatchId() = prefs.edit().remove("last_match_id").apply()

    /** Selected match mode: normal, combo, elemental, vs_bot. Default: normal */
    fun getMatchMode(): String = prefs.getString("match_mode", "normal") ?: "normal"
    fun saveMatchMode(mode: String) = prefs.edit().putString("match_mode", mode).apply()

    /** True if the user has not completed the first-launch tutorial. Default: true. */
    fun isFirstLaunch(): Boolean = prefs.getBoolean("tutorial_completed", false).not()

    /** Marks the tutorial as completed (first launch finished). */
    fun setTutorialCompleted() = prefs.edit().putBoolean("tutorial_completed", true).apply()

    /** Use local bot (MockMatchDataSource) instead of backend when playing vs bot. For testing. */
    fun useLocalBot(): Boolean = prefs.getBoolean("use_local_bot", false)
    fun setUseLocalBot(use: Boolean) = prefs.edit().putBoolean("use_local_bot", use).apply()
}
