package com.prod.prodfinal.domain.bot

/**
 * Результат выбора хода бота.
 *
 * @property cardId      ID карты, которую нужно сыграть
 * @property cellIndex   Индекс клетки 0–8 (row-major: row = index/3, col = index%3)
 * @property debugReason Краткое объяснение выбора (для логирования)
 */
data class BotMoveResult(
    val cardId: String,
    val cellIndex: Int,
    val debugReason: String
)
