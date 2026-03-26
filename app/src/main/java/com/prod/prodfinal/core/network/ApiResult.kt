package com.prod.prodfinal.core.network

import com.prod.prodfinal.core.util.ErrorMapper
import com.prod.prodfinal.core.network.ApiErrorParser
import com.prod.prodfinal.debug.DebugLogger

/**
 * Result of a single API call, wrapping success data or a typed error.
 *
 * - [Success] — HTTP 2xx; [data] is the deserialized response body.
 * - [Error]   — HTTP 4xx/5xx; [code] is the HTTP status code, [message] is a user-facing string
 *               from [ErrorMapper.mapHttpError]. Code `-1` signals a non-HTTP exception (e.g.
 *               serialization failure) that reached the catch-all branch.
 * - [NetworkError] — `IOException` or similar connectivity failure; [throwable] carries the cause.
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val code: Int, val message: String) : ApiResult<Nothing>()
    data class NetworkError(val throwable: Throwable) : ApiResult<Nothing>()
}

/**
 * Executes [call] and maps the outcome to [ApiResult].
 *
 * Logs all non-success outcomes to [debugLogger] under [tag]. Safe to call from any coroutine
 * context — does not rethrow; callers must handle all three result types.
 *
 * @param debugLogger optional; pass null to suppress debug logging (e.g. in tests).
 * @param tag         log tag used in [DebugLogger] entries.
 * @param call        the suspend Retrofit call to execute.
 * @return [ApiResult.Success] on HTTP 2xx, [ApiResult.Error] on HTTP error or unexpected
 *         exception, [ApiResult.NetworkError] on `IOException`.
 */
suspend fun <T> safeApiCall(
    debugLogger: DebugLogger? = null,
    tag: String = "API",
    call: suspend () -> T
): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: retrofit2.HttpException) {
        val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        debugLogger?.log(
            message = "HTTP ${e.code()}: ${e.message()} | url: ${e.response()?.raw()?.request?.url} | body: $body\n${e.stackTraceToString()}",
            tag = tag
        )
        val message = ApiErrorParser.parseMessage(e, body)
        ApiResult.Error(e.code(), message)
    } catch (e: java.io.IOException) {
        debugLogger?.log(
            message = "IOException: ${e.message}\n${e.stackTraceToString()}",
            tag = tag
        )
        ApiResult.NetworkError(e)
    } catch (e: Exception) {
        debugLogger?.log(
            message = "Exception: ${e.message}\n${e.stackTraceToString()}",
            tag = tag
        )
        ApiResult.Error(-1, ErrorMapper.mapNetworkError(e))
    }
}
