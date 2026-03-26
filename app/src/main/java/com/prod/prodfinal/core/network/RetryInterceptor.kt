package com.prod.prodfinal.core.network

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Retries idempotent GET requests on transient network failures.
 * Up to 2 retries with exponential backoff (100ms, 200ms).
 */
class RetryInterceptor(
    private val maxRetries: Int = 2
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.method != "GET") {
            return chain.proceed(request)
        }
        var lastException: IOException? = null
        repeat(maxRetries + 1) { attempt ->
            try {
                return chain.proceed(request)
            } catch (e: IOException) {
                lastException = e
                if (attempt == maxRetries) throw e
                if (e !is SocketTimeoutException && e !is java.net.ConnectException) throw e
                Thread.sleep(50L * (1L shl attempt))
            }
        }
        throw lastException ?: IOException("Unknown error")
    }
}
