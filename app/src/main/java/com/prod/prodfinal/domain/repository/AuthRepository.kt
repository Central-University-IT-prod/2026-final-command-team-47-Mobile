package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.AuthResult
import com.prod.prodfinal.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    /**
     * Registers a new account and immediately logs in on success.
     *
     * Tokens are persisted to [com.prod.prodfinal.data.local.datasource.AuthSessionDataStore]
     * on success and injected automatically into all subsequent requests by [com.prod.prodfinal.core.network.AuthInterceptor].
     *
     * @return [AuthResult.Success] with the new session, or [AuthResult.Error] with a message.
     */
    suspend fun register(email: String, displayName: String?, password: String): AuthResult

    /**
     * Authenticates with [email] and [password]; persists the returned tokens on success.
     *
     * @return [AuthResult.Success] with the session, or [AuthResult.Error] with a message.
     */
    suspend fun login(email: String, password: String): AuthResult

    /**
     * Invalidates the local session by clearing tokens from DataStore.
     * Does not make a server-side logout request (no endpoint available).
     */
    suspend fun logout()

    /**
     * Emits the current [AuthSession] from DataStore, or null if not logged in.
     * Updates reactively when tokens are refreshed or the session is cleared.
     */
    fun getCurrentUser(): Flow<AuthSession?>

    /** Emits true while a valid session exists in DataStore. */
    fun isLoggedIn(): Flow<Boolean>
}
