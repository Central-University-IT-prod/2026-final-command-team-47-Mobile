package com.prod.prodfinal.core.network

import com.prod.prodfinal.core.network.di.RetryClient
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.domain.model.AuthSession
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Intercepts 401 responses, refreshes the access token, and retries the original request once.
 *
 * **Concurrency model**: OkHttp dispatches calls on multiple threads simultaneously. If two
 * threads each receive a 401 at the same time, only one should actually call the refresh endpoint;
 * the other should wait and reuse the new token. A [ReentrantLock] + [java.util.concurrent.locks.Condition]
 * is used instead of a coroutine `Mutex` because OkHttp interceptors run on blocking threads,
 * not inside a coroutine context.
 *
 * Flow for a thread that arrives while refresh is already in progress (`waitedForRefresh = true`):
 * 1. Blocks on `refreshDone.await()` inside the lock.
 * 2. When signalled, reads the freshly stored token and immediately retries — does not refresh again.
 *
 * **Loop prevention**: the retried request carries the `X-Retry-After-Refresh` header; any
 * subsequent 401 on that request is passed through unchanged.
 */
@Singleton
class TokenRefreshInterceptor @Inject constructor(
    private val authSessionDataStore: AuthSessionDataStore,
    private val json: Json,
    @RetryClient private val retryOkHttpClient: OkHttpClient
) : Interceptor {

    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var refreshInProgress = false

    private val lock = ReentrantLock()
    private val refreshDone = lock.newCondition()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (response.code != 401) return response

        if (request.url.encodedPath.contains("auth/token/refresh") ||
            request.header("X-Retry-After-Refresh") != null
        ) {
            return response
        }

        val refreshToken = authSessionDataStore.getRefreshTokenSync()
        if (refreshToken.isNullOrBlank()) {
            return response
        }

        var waitedForRefresh = false
        lock.withLock {
            while (refreshInProgress) {
                refreshDone.await()
                waitedForRefresh = true
            }
            if (waitedForRefresh) {
                val newToken = authSessionDataStore.getAccessTokenSync()
                if (newToken != null) {
                    response.close()
                    return retryRequest(request)
                }
            }
            refreshInProgress = true
        }

        try {
            val newSession = performRefresh(refreshToken)
            if (newSession != null) {
                authSessionDataStore.saveSessionBlocking(newSession)
                response.close()
                return retryRequest(request)
            } else {
                authSessionDataStore.clearSessionBlocking()
                return response
            }
        } finally {
            lock.withLock {
                refreshInProgress = false
                refreshDone.signalAll()
            }
        }
    }

    private fun performRefresh(refreshToken: String): AuthSession? {
        val url = ApiConstants.PLAYER_SERVICE_BASE_URL + "api/v1/auth/token/refresh"
        val body = json.encodeToString(RefreshPayload.serializer(), RefreshPayload(refreshToken))
        val request = Request.Builder()
            .url(url)
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        return try {
            val response = refreshClient.newCall(request).execute()
            if (!response.isSuccessful) return null
            val bodyStr = response.body?.string() ?: return null
            val dto = json.decodeFromString<TokenRefreshResponse>(bodyStr)
            val current = authSessionDataStore.getSessionSync()
            AuthSession(
                userId = dto.userId,
                username = current?.username ?: dto.userId,
                createdAt = current?.createdAt ?: 0L,
                accessToken = dto.accessToken,
                refreshToken = dto.refreshToken,
                displayName = current?.displayName
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun retryRequest(originalRequest: Request): Response {
        val newRequest = originalRequest.newBuilder()
            .removeHeader("Authorization")
            .addHeader("X-Retry-After-Refresh", "1")
            .build()
        return retryOkHttpClient.newCall(newRequest).execute()
    }

    @kotlinx.serialization.Serializable
    private data class RefreshPayload(
        @kotlinx.serialization.SerialName("refreshToken") val refreshToken: String
    )

    @kotlinx.serialization.Serializable
    private data class TokenRefreshResponse(
        @kotlinx.serialization.SerialName("accessToken") val accessToken: String,
        @kotlinx.serialization.SerialName("refreshToken") val refreshToken: String,
        @kotlinx.serialization.SerialName("userId") val userId: String
    )
}
