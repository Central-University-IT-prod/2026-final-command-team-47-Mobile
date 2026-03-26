package com.prod.prodfinal.domain.model

/**
 * Game mode for match selection.
 * Maps to backend modifiers (PLUS, COMBO, ELEMENTAL implemented; OPEN, SUDDEN_DEATH, REVERSE, SAME not yet).
 * NORMAL = no modifiers; VS_BOT = play against backend bot.
 */
enum class MatchMode(
    val apiValue: String,
    val displayName: String,
    val modifierValue: String?,
    val isImplementedOnBackend: Boolean = true
) {
    NORMAL("normal", "Обычный", null),
    PLUS("plus", "Плюс", "PLUS"),
    COMBO("combo", "Комбо", "COMBO"),
    ELEMENTAL("elemental", "Элементальный", "ELEMENTAL"),
    OPEN("open", "Открытый", "OPEN", false),
    SUDDEN_DEATH("sudden_death", "Внезапная смерть", "SUDDEN_DEATH", false),
    REVERSE("reverse", "Реверс", "REVERSE", false),
    SAME("same", "Одинаковые", "SAME", false),
    VS_BOT("vs_bot", "С ботом", null)
}
