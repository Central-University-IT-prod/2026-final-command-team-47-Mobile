package com.prod.prodfinal.debug

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Interceptor
import okhttp3.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class ApiLogEntry(
    val timestamp: String,
    val timestampMillis: Long,
    val method: String,
    val url: String,
    val requestBody: String?,
    val responseCode: Int,
    val responseBody: String?,
    val durationMs: Long
)

@Singleton
class DebugLogInterceptor @Inject constructor() : Interceptor {

    private val _logsList = mutableListOf<ApiLogEntry>()
    private val _logs = MutableStateFlow<List<ApiLogEntry>>(emptyList())
    val logs: StateFlow<List<ApiLogEntry>> = _logs.asStateFlow()

    private val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.currentTimeMillis()

        val requestBody = try {
            val buffer = okio.Buffer()
            request.body?.writeTo(buffer)
            buffer.readUtf8().take(500)
        } catch (_: Exception) {
            null
        }

        val response = chain.proceed(request)
        val duration = System.currentTimeMillis() - startTime

        val responseBody = try {
            val source = response.body?.source()
            source?.request(Long.MAX_VALUE)
            source?.buffer?.clone()?.readUtf8()?.take(500)
        } catch (_: Exception) {
            null
        }

        val entry = ApiLogEntry(
            timestamp = dateFormat.format(Date()),
            timestampMillis = startTime,
            method = request.method,
            url = request.url.toString(),
            requestBody = requestBody,
            responseCode = response.code,
            responseBody = responseBody,
            durationMs = duration
        )

        synchronized(_logsList) {
            _logsList.add(0, entry)
            if (_logsList.size > 50) _logsList.removeLast()
            _logs.value = _logsList.toList()
        }

        return response
    }

    fun clearLogs() {
        synchronized(_logsList) {
            _logsList.clear()
            _logs.value = emptyList()
        }
    }
}
