package com.prod.prodfinal.core.network

object ApiConstants {
    // Match service — the only active backend service
    const val MATCH_SERVICE_BASE_URL = "http://example.com:8080/"

    // Cards catalog (Картотека)
    const val CARDS_CATALOG_BASE_URL = "http://example.com:8083/"

    // Player service (Игрок) — auth, decks, cards
    const val PLAYER_SERVICE_BASE_URL = "http://example.com:8082/"

    // Shop service — storefront, boosters, ecosystem tasks
    const val SHOP_SERVICE_BASE_URL = "http://example.com:8084/"

    // Season service — текущий сезон, рейтинг, топ игроков
    const val SEASON_SERVICE_BASE_URL = "http://example.com:8085/"

    /** Yandex Object Storage public base URL for card artwork. Used when backend returns relative paths. */
    const val CATALOG_STORAGE_PUBLIC_BASE_URL = "https://storage.yandexcloud.net/prodam-makaroni"

    /**
     * Resolves artwork URL: if relative (does not start with http/https), prepends [CATALOG_STORAGE_PUBLIC_BASE_URL].
     */
    fun resolveArtworkUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        if (url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
            return url
        }
        val base = CATALOG_STORAGE_PUBLIC_BASE_URL.trimEnd('/')
        val path = url.trimStart('/')
        return "$base/$path"
    }

    // Tuned for slow connections — longer timeouts reduce premature failures
    const val CONNECT_TIMEOUT_SECONDS = 20L
    const val READ_TIMEOUT_SECONDS = 25L
    const val WRITE_TIMEOUT_SECONDS = 25L

    // Polling interval for match state updates (ms) — 3s for poor network resilience
    const val MATCH_POLL_INTERVAL_MS = 3000L
}
