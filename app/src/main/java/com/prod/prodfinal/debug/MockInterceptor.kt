package com.prod.prodfinal.debug

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockInterceptor @Inject constructor(
    @param:ApplicationContext private val context: Context
) : Interceptor {

    var isEnabled: Boolean = false

    private val mockMapping = mapOf(
        "progress" to "mock/progress_response.json",
        "matches/find" to "mock/match_find_response.json",
        "matches/" to "mock/match_state.json",
        "decks" to "mock/decks.json",
        "storefront" to "mock/storefront.json",
        "friend-requests" to "mock/friend_requests.json",
        "cards" to "mock/cards.json"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!isEnabled) return chain.proceed(chain.request())

        val request = chain.request()
        val path = request.url.encodedPath.removePrefix("/v1/").removePrefix("/")

        val assetFile = mockMapping.entries
            .firstOrNull { path.contains(it.key) }
            ?.value

        if (assetFile != null) {
            val json = try {
                context.assets.open(assetFile).bufferedReader().readText()
            } catch (_: Exception) {
                """{"error": "Mock file not found: $assetFile"}"""
            }

            return Response.Builder()
                .code(200)
                .message("OK (Mock)")
                .protocol(Protocol.HTTP_1_1)
                .request(request)
                .body(json.toResponseBody("application/json".toMediaType()))
                .build()
        }

        return chain.proceed(request)
    }
}
