package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Triggers a refresh of cards data (catalog + player collection).
 * Emit when cards are modified (e.g. admin update, create) so Collection and Deck screens get fresh data.
 */
@Singleton
class CardsRefreshTrigger @Inject constructor(
    private val apiCache: ApiCache
) {
    private val _trigger = MutableSharedFlow<Unit>(replay = 0)
    val trigger: SharedFlow<Unit> = _trigger.asSharedFlow()

    suspend fun emit() {
        apiCache.invalidate(ApiCache.KEY_CATALOG)
        apiCache.invalidate(ApiCache.KEY_PLAYER_CARDS)
        _trigger.emit(Unit)
    }
}
