package com.prod.prodfinal.core.util

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMapperTest {

    // --- mapHttpError ---

    @Test
    fun `mapHttpError 400 returns bad request message`() {
        assertEquals("Некорректный запрос.", ErrorMapper.mapHttpError(400))
    }

    @Test
    fun `mapHttpError 401 returns auth message`() {
        assertEquals("Необходима авторизация.", ErrorMapper.mapHttpError(401))
    }

    @Test
    fun `mapHttpError 403 returns forbidden message`() {
        assertEquals("Доступ запрещён.", ErrorMapper.mapHttpError(403))
    }

    @Test
    fun `mapHttpError 404 returns not found message`() {
        assertEquals("Ресурс не найден.", ErrorMapper.mapHttpError(404))
    }

    @Test
    fun `mapHttpError 409 returns conflict message`() {
        assertEquals("Конфликт данных. Попробуйте снова.", ErrorMapper.mapHttpError(409))
    }

    @Test
    fun `mapHttpError 429 returns rate limit message`() {
        assertEquals("Слишком много запросов. Подождите немного.", ErrorMapper.mapHttpError(429))
    }

    @Test
    fun `mapHttpError 500 returns server error message`() {
        assertEquals("Внутренняя ошибка сервера.", ErrorMapper.mapHttpError(500))
    }

    @Test
    fun `mapHttpError 502 returns unavailable message`() {
        assertEquals("Сервер временно недоступен. Попробуйте позже.", ErrorMapper.mapHttpError(502))
    }

    @Test
    fun `mapHttpError 503 returns unavailable message`() {
        assertEquals("Сервер временно недоступен. Попробуйте позже.", ErrorMapper.mapHttpError(503))
    }

    @Test
    fun `mapHttpError 504 returns unavailable message`() {
        assertEquals("Сервер временно недоступен. Попробуйте позже.", ErrorMapper.mapHttpError(504))
    }

    @Test
    fun `mapHttpError unknown code returns generic message with code`() {
        val msg = ErrorMapper.mapHttpError(418)
        assertTrue("Expected message to contain code 418", msg.contains("418"))
    }

    @Test
    fun `mapHttpError messages do not expose raw exception details`() {
        for (code in listOf(400, 401, 403, 404, 409, 500, 502, 503, 504)) {
            val msg = ErrorMapper.mapHttpError(code)
            assertFalse("Message should not contain 'Exception'", msg.contains("Exception", ignoreCase = true))
            assertFalse("Message should not contain 'HTTP'", msg.contains("HTTP", ignoreCase = true))
        }
    }

    // --- mapNetworkError ---

    @Test
    fun `mapNetworkError UnknownHostException returns no internet message`() {
        val msg = ErrorMapper.mapNetworkError(UnknownHostException("host not found"))
        assertEquals("Нет подключения к интернету.", msg)
    }

    @Test
    fun `mapNetworkError SocketTimeoutException returns timeout message`() {
        val msg = ErrorMapper.mapNetworkError(SocketTimeoutException("timeout"))
        assertEquals("Время ожидания истекло. Проверьте соединение.", msg)
    }

    @Test
    fun `mapNetworkError IOException returns network error message`() {
        val msg = ErrorMapper.mapNetworkError(IOException("io error"))
        assertEquals("Ошибка сети. Проверьте соединение и попробуйте снова.", msg)
    }

    @Test
    fun `mapNetworkError unknown exception returns generic message`() {
        val msg = ErrorMapper.mapNetworkError(RuntimeException("something went wrong"))
        assertEquals("Неизвестная ошибка. Попробуйте снова.", msg)
    }

    // --- mapMatchmakingError ---

    @Test
    fun `mapMatchmakingError TimeoutCancellationException returns bot fallback message`() {
        val e: TimeoutCancellationException = runBlocking {
            try {
                withTimeout(1L) { delay(1000L) }
                error("unreachable")
            } catch (ex: TimeoutCancellationException) {
                ex
            }
        }
        val msg = ErrorMapper.mapMatchmakingError(e)
        assertEquals("Не удалось найти соперника. Запустим игру с ботом.", msg)
    }

    @Test
    fun `mapMatchmakingError IOException delegates to mapNetworkError`() {
        val msg = ErrorMapper.mapMatchmakingError(IOException("network"))
        assertEquals("Ошибка сети. Проверьте соединение и попробуйте снова.", msg)
    }

    @Test
    fun `mapMatchmakingError unknown exception delegates to mapNetworkError`() {
        val msg = ErrorMapper.mapMatchmakingError(RuntimeException("oops"))
        assertEquals("Неизвестная ошибка. Попробуйте снова.", msg)
    }
}
