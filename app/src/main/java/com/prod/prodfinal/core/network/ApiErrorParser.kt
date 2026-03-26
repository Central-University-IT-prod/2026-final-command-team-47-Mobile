package com.prod.prodfinal.core.network

import com.prod.prodfinal.core.util.ErrorMapper
import com.prod.prodfinal.data.api.dto.ErrorResponseDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import retrofit2.HttpException

/**
 * Parses error body from backend HTTP responses.
 * Backend (8082, 8083) returns ErrorResponseDto: { code, message, timestamp }.
 * Match service (8080) may return MatchmakingResponseDto on 400 with message field.
 */
object ApiErrorParser {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Extracts user-facing message from [HttpException].
     * Tries to parse body as ErrorResponseDto first; falls back to generic [ErrorMapper] by status code.
     *
     * @param body Pre-read error body (use when body was already consumed for logging).
     *             If null or blank, attempts to read from [exception]; ResponseBody can only be read once.
     */
    fun parseMessage(exception: HttpException, body: String? = null): String {
        val bodyToUse = body?.takeIf { it.isNotBlank() }
            ?: runCatching { exception.response()?.errorBody()?.string() }.getOrNull()?.takeIf { it.isNotBlank() }
            ?: ""
        if (bodyToUse.isNotBlank()) {
            runCatching {
                val dto = json.decodeFromString<ErrorResponseDto>(bodyToUse)
                // Prefer backend code mapping, then shop message mapping, else raw message
                mapBackendCode(dto.code)
                    ?: mapShopMessage(dto.message)
                    ?: dto.message?.takeIf { it.isNotBlank() }
            }.getOrNull()?.let { return it }
            // Fallback: extract "message" from raw JSON (Shop API 8084 format)
            runCatching {
                val obj = json.parseToJsonElement(bodyToUse).jsonObject
                val rawMessage = (obj["message"] as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() }
                rawMessage?.let { mapShopMessage(it) ?: it }
            }.getOrNull()?.let { return it }
        }
        return ErrorMapper.mapHttpError(exception.code())
    }

    /**
     * Maps Shop API (8084) message strings to user-friendly Russian.
     */
    private fun mapShopMessage(message: String?): String? = when {
        message.isNullOrBlank() -> null
        message.contains("friend match context", ignoreCase = true) ->
            "Сервис друзей временно недоступен. Попробуйте позже."
        message.contains("MATCHMAKING_ERROR", ignoreCase = true) ->
            "Ошибка поиска матча. Попробуйте позже."
        message.contains("Guaranteed drop pool cannot be empty", ignoreCase = true) ->
            "Пул гарантированных карт не может быть пуст при guaranteedCards > 0. Добавьте хотя бы одну карту в пул «Гарант.»."
        message.contains("guaranteed pool is empty", ignoreCase = true) -> "Пул гарантированных карт бустера пуст"
        (message.contains("Standard drop pool cannot be empty", ignoreCase = true) ||
            message.contains("standard pool is empty", ignoreCase = true)) ->
            "Добавьте хотя бы одну карту в пул «Станд.» — стандартный пул не может быть пустым"
        message.contains("pool is empty", ignoreCase = true) -> "Пул карт бустера пуст"
        message.contains("Insufficient coins", ignoreCase = true) -> "Недостаточно монет"
        message.contains("cardIds must not contain duplicates", ignoreCase = true) ->
            "В пуле карт не должно быть дубликатов. Уберите повторяющиеся карты."
        else -> null
    }

    /**
     * Maps backend error code (e.g. NOT_FOUND, USER_NOT_FOUND) to user-friendly message.
     */
    fun mapBackendCode(code: String?): String? = when (code?.uppercase()) {
        "NOT_FOUND", "USER_NOT_FOUND", "FRIEND_NOT_FOUND" -> "Пользователь не найден"
        "ALREADY_EXISTS", "EMAIL_TAKEN" -> "Email уже зарегистрирован"
        "FRIEND_REQUEST_ALREADY_SENT" -> "Запрос уже отправлен"
        "INVALID_CREDENTIALS", "WRONG_PASSWORD" -> "Неверный пароль"
        "BAD_REQUEST", "VALIDATION_ERROR" -> "Некорректные данные"
        "UNAUTHORIZED" -> "Необходима авторизация"
        "FORBIDDEN" -> "Доступ запрещён"
        "DECK_NOT_FOUND" -> "Колода не найдена"
        "NO_ACTIVE_DECK", "EMPTY_DECK" -> "Выберите колоду с 5 картами"
        "MATCHMAKING_ERROR" -> "Ошибка поиска матча. Попробуйте позже."
        else -> null
    }
}
