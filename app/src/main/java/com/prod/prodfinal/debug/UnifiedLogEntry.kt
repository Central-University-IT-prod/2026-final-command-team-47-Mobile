package com.prod.prodfinal.debug

sealed class UnifiedLogEntry {
    abstract val timestampMillis: Long

    data class Api(val entry: ApiLogEntry) : UnifiedLogEntry() {
        override val timestampMillis: Long = entry.timestampMillis
    }

    data class Error(val entry: DebugLogEntry) : UnifiedLogEntry() {
        override val timestampMillis: Long = entry.timestampMillis
    }
}
