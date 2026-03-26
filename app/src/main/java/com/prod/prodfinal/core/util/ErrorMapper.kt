package com.prod.prodfinal.core.util

import kotlinx.coroutines.TimeoutCancellationException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorMapper {

    fun mapHttpError(code: Int): String = when (code) {
        400 -> "Некорректный запрос."
        401 -> "Необходима авторизация."
        403 -> "Доступ запрещён."
        404 -> "Ресурс не найден."
        409 -> "Конфликт данных. Попробуйте снова."
        429 -> "Слишком много запросов. Подождите немного."
        500 -> "Внутренняя ошибка сервера."
        502, 503, 504 -> "Сервер временно недоступен. Попробуйте позже."
        else -> "Произошла ошибка ($code). Попробуйте снова."
    }

    fun mapNetworkError(throwable: Throwable): String = when (throwable) {
        is UnknownHostException -> "Нет подключения к интернету."
        is SocketTimeoutException -> "Время ожидания истекло. Проверьте соединение."
        is IOException -> "Ошибка сети. Проверьте соединение и попробуйте снова."
        else -> "Неизвестная ошибка. Попробуйте снова."
    }

    fun mapMatchmakingError(throwable: Throwable): String = when (throwable) {
        is TimeoutCancellationException -> "Не удалось найти соперника. Запустим игру с ботом."
        else -> mapNetworkError(throwable)
    }
}
