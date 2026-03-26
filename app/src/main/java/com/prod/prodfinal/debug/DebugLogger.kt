package com.prod.prodfinal.debug

import android.util.Log
import com.prod.prodfinal.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

data class DebugLogEntry(
    val timestamp: String,
    val timestampMillis: Long,
    val tag: String,
    val message: String
)

@Singleton
class DebugLogger @Inject constructor() {

    private val _entries = MutableStateFlow<List<DebugLogEntry>>(emptyList())
    val entries: StateFlow<List<DebugLogEntry>> = _entries.asStateFlow()

    private val dateFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    fun log(message: String, tag: String = "App") {
        val now = System.currentTimeMillis()
        val entry = DebugLogEntry(
            timestamp = dateFormat.format(Date(now)),
            timestampMillis = now,
            tag = tag,
            message = message
        )
        _entries.update { current -> (listOf(entry) + current).take(200) }
        if (BuildConfig.DEBUG) Log.d(tag, message)
    }

    fun clear() {
        _entries.value = emptyList()
    }
}
