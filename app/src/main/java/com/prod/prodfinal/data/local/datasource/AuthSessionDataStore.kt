package com.prod.prodfinal.data.local.datasource

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.prod.prodfinal.domain.model.AuthSession
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.authDataStore by preferencesDataStore(name = "auth_session")

@Singleton
class AuthSessionDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val CREATED_AT = longPreferencesKey("created_at")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
    }

    val sessionFlow: Flow<AuthSession?> = context.authDataStore.data.map { prefs ->
        val userId = prefs[Keys.USER_ID] ?: return@map null
        val accessToken = prefs[Keys.ACCESS_TOKEN] ?: return@map null
        val username = prefs[Keys.USERNAME] ?: userId
        val createdAt = prefs[Keys.CREATED_AT] ?: 0L
        val refreshToken = prefs[Keys.REFRESH_TOKEN]
        val displayName = prefs[Keys.DISPLAY_NAME]
        AuthSession(
            userId = userId,
            username = username,
            createdAt = createdAt,
            accessToken = accessToken,
            refreshToken = refreshToken,
            displayName = displayName
        )
    }

    val isLoggedInFlow: Flow<Boolean> = sessionFlow.map { it != null }

    /** Synchronous access for OkHttp interceptors. Returns null if not logged in. */
    fun getAccessTokenSync(): String? = runBlocking {
        context.authDataStore.data.first()[Keys.ACCESS_TOKEN]
    }

    /** Synchronous access for token refresh. Returns null if not logged in. */
    fun getRefreshTokenSync(): String? = runBlocking {
        context.authDataStore.data.first()[Keys.REFRESH_TOKEN]
    }

    /** Synchronous session read for token refresh flow. */
    fun getSessionSync(): AuthSession? = runBlocking {
        val prefs = context.authDataStore.data.first()
        val userId = prefs[Keys.USER_ID] ?: return@runBlocking null
        val accessToken = prefs[Keys.ACCESS_TOKEN] ?: return@runBlocking null
        val username = prefs[Keys.USERNAME] ?: userId
        val createdAt = prefs[Keys.CREATED_AT] ?: 0L
        val refreshToken = prefs[Keys.REFRESH_TOKEN]
        val displayName = prefs[Keys.DISPLAY_NAME]
        AuthSession(
            userId = userId,
            username = username,
            createdAt = createdAt,
            accessToken = accessToken,
            refreshToken = refreshToken,
            displayName = displayName
        )
    }

    /** Blocking save for use from OkHttp interceptor. */
    fun saveSessionBlocking(session: AuthSession) {
        runBlocking { saveSession(session) }
    }

    /** Blocking clear for use from OkHttp interceptor. */
    fun clearSessionBlocking() {
        runBlocking { clearSession() }
    }

    suspend fun saveSession(session: AuthSession) {
        context.authDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.USERNAME] = session.username
            prefs[Keys.CREATED_AT] = session.createdAt
            session.accessToken?.let { prefs[Keys.ACCESS_TOKEN] = it }
            session.refreshToken?.let { prefs[Keys.REFRESH_TOKEN] = it }
            session.displayName?.let { prefs[Keys.DISPLAY_NAME] = it }
        }
    }

    suspend fun clearSession() {
        context.authDataStore.edit { it.clear() }
    }
}
