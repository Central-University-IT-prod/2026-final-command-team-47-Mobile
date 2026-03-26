package com.prod.prodfinal.core.network

/**
 * Thrown when an API call fails with a user-facing error message (e.g. from backend ErrorResponse).
 * Use [ApiErrorParser.parseMessage] to extract the message from [retrofit2.HttpException].
 */
class ApiException(
    override val message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)
