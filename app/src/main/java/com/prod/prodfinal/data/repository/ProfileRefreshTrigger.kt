package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Triggers a refresh of profile data (progress).
 * Emit when mock data is toggled so ProfileScreen gets fresh data from backend.
 */
@Singleton
class ProfileRefreshTrigger @Inject constructor(
    private val apiCache: ApiCache
) {
    private val _trigger = MutableSharedFlow<Unit>(replay = 1)
    val trigger: SharedFlow<Unit> = _trigger.asSharedFlow()

    suspend fun emit() {
        apiCache.invalidate(ApiCache.KEY_PROGRESS)
        _trigger.emit(Unit)
    }
}
