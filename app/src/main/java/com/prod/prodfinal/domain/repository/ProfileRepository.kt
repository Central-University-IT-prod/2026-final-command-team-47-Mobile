package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.Player
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {

    /**
     * Deletes the current user account. On success, clears local session.
     * Caller should navigate to login/auth screen.
     */
    suspend fun deleteAccount(): Result<Unit>

    /**
     * Returns a [Flow] that emits the current player's profile from the server (port 8080).
     *
     * Network-only; no local cache. On error, the flow completes without emitting — callers
     * should treat an absent emission as an error state. Rating displayed here may differ from
     * [com.prod.prodfinal.core.preferences.PlayerPreferences.getRating] which is updated
     * optimistically after each match result.
     */
    fun getProfile(): Flow<Player>
}
