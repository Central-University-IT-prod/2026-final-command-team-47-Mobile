package com.prod.prodfinal.core.network

import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for the early-return (passthrough) branches of [TokenRefreshInterceptor].
 *
 * The full refresh flow (401 → POST /auth/token/refresh → retry original request) cannot be
 * tested at the unit level because [TokenRefreshInterceptor.performRefresh] builds a private
 * OkHttpClient using [ApiConstants.PLAYER_SERVICE_BASE_URL], which is a compile-time constant
 * that cannot be overridden at runtime.  An end-to-end test of that path requires either
 * refactoring the URL out as an injectable parameter or running an integration test with a
 * real/embedded server.
 */
class TokenRefreshInterceptorTest {

    private val authSessionDataStore: AuthSessionDataStore = mockk(relaxed = true)
    private val retryOkHttpClient: OkHttpClient = mockk()
    private val json: Json = Json { ignoreUnknownKeys = true }

    private lateinit var interceptor: TokenRefreshInterceptor

    @Before
    fun setup() {
        interceptor = TokenRefreshInterceptor(authSessionDataStore, json, retryOkHttpClient)
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private fun buildRequest(path: String = "/api/v1/data"): Request =
        Request.Builder().url("http://example.com$path").build()

    private fun buildResponse(request: Request, code: Int): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code == 200) "OK" else "Unauthorized")
            .body("".toResponseBody())
            .build()

    private fun chainReturning(request: Request, response: Response): Interceptor.Chain {
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns request
        every { chain.proceed(any()) } returns response
        return chain
    }

    // ── passthrough branches ──────────────────────────────────────────────────

    @Test
    fun `non-401 response is returned as-is without touching auth store`() {
        val request = buildRequest()
        val chain = chainReturning(request, buildResponse(request, 200))

        val result = interceptor.intercept(chain)

        assertEquals(200, result.code)
        verify(exactly = 0) { authSessionDataStore.getRefreshTokenSync() }
    }

    @Test
    fun `401 on the token-refresh path is returned without triggering another refresh`() {
        val request = buildRequest("/api/v1/auth/token/refresh")
        val chain = chainReturning(request, buildResponse(request, 401))

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
        verify(exactly = 0) { authSessionDataStore.getRefreshTokenSync() }
    }

    @Test
    fun `401 with X-Retry-After-Refresh header does not trigger a second refresh`() {
        val request = buildRequest().newBuilder()
            .addHeader("X-Retry-After-Refresh", "1")
            .build()
        val chain = chainReturning(request, buildResponse(request, 401))

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
        verify(exactly = 0) { authSessionDataStore.getRefreshTokenSync() }
    }

    @Test
    fun `401 with null refresh token returns the original 401 without refresh`() {
        val request = buildRequest()
        val chain = chainReturning(request, buildResponse(request, 401))
        every { authSessionDataStore.getRefreshTokenSync() } returns null

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
    }

    @Test
    fun `401 with blank refresh token returns the original 401 without refresh`() {
        val request = buildRequest()
        val chain = chainReturning(request, buildResponse(request, 401))
        every { authSessionDataStore.getRefreshTokenSync() } returns "   "

        val result = interceptor.intercept(chain)

        assertEquals(401, result.code)
    }
}
