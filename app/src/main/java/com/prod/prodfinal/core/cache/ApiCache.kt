package com.prod.prodfinal.core.cache

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-memory cache for API responses. Data is considered fresh for 10 minutes.
 * Thread-safe via ConcurrentHashMap.
 */
@Singleton
class ApiCache @Inject constructor() {

    private val cache = ConcurrentHashMap<String, CachedEntry<*>>()

    private data class CachedEntry<T>(val data: T, val timestamp: Long)

    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String): T? {
        val entry = cache[key] as? CachedEntry<T> ?: return null
        if (System.currentTimeMillis() - entry.timestamp > TTL_MS) {
            cache.remove(key)
            return null
        }
        return entry.data
    }

    fun <T> put(key: String, data: T) {
        cache[key] = CachedEntry(data, System.currentTimeMillis())
    }

    fun invalidate(key: String) {
        cache.remove(key)
    }

    fun invalidateAll() {
        cache.clear()
    }

    companion object {
        private const val TTL_MS = 10 * 60 * 1000L // 10 minutes

        const val KEY_PROGRESS = "progress"
        const val KEY_DECKS = "decks"
        const val KEY_FRIENDS = "friends"
        const val KEY_FRIEND_REQUESTS = "friend_requests_incoming"
        fun keyFriendProfile(userId: String) = "friend_profile_$userId"
        const val KEY_CATALOG = "catalog"
        const val KEY_PLAYER_CARDS = "player_cards"
    }
}
