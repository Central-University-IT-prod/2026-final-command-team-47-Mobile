package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.network.ApiErrorParser
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.LoginRequestDto
import com.prod.prodfinal.data.api.dto.player.RefreshTokenRequestDto
import com.prod.prodfinal.data.api.dto.player.RegisterRequestDto
import com.prod.prodfinal.data.local.datasource.AuthSessionDataStore
import com.prod.prodfinal.domain.model.AuthResult
import com.prod.prodfinal.domain.model.AuthSession
import com.prod.prodfinal.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteAuthRepositoryImpl @Inject constructor(
    private val playerApi: PlayerApi,
    private val authSessionDataStore: AuthSessionDataStore
) : AuthRepository {

    override suspend fun register(email: String, displayName: String?, password: String): AuthResult {
        return try {
            val response = playerApi.register(
                RegisterRequestDto(
                    email = email.trim(),
                    password = password,
                    displayName = displayName?.takeIf { it.isNotBlank() }
                )
            )
            val session = AuthSession(
                userId = response.userId,
                username = displayName ?: email,
                createdAt = System.currentTimeMillis(),
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                displayName = displayName
            )
            authSessionDataStore.saveSession(session)
            AuthResult.Success(
                userId = response.userId,
                username = displayName ?: email,
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                displayName = displayName
            )
        } catch (e: HttpException) {
            val backendMessage = ApiErrorParser.parseMessage(e)
            val code = when (e.code()) {
                400 -> "email_invalid"
                409 -> "email_taken"
                else -> "register_failed"
            }
            AuthResult.Error(if (code != "register_failed") code else backendMessage)
        } catch (e: Exception) {
            AuthResult.Error("register_failed")
        }
    }

    override suspend fun login(email: String, password: String): AuthResult {
        return try {
            val response = playerApi.login(
                LoginRequestDto(email = email.trim(), password = password)
            )
            val session = AuthSession(
                userId = response.userId,
                username = email,
                createdAt = System.currentTimeMillis(),
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                displayName = email
            )
            authSessionDataStore.saveSession(session)
            AuthResult.Success(
                userId = response.userId,
                username = email,
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                displayName = email
            )
        } catch (e: HttpException) {
            val backendMessage = ApiErrorParser.parseMessage(e)
            val code = when (e.code()) {
                401 -> "wrong_password"
                404 -> "user_not_found"
                400 -> "email_invalid"
                else -> "login_failed"
            }
            AuthResult.Error(if (code != "login_failed") code else backendMessage)
        } catch (e: Exception) {
            AuthResult.Error("login_failed")
        }
    }

    override suspend fun logout() {
        authSessionDataStore.clearSession()
    }

    override fun getCurrentUser(): Flow<AuthSession?> = authSessionDataStore.sessionFlow

    override fun isLoggedIn(): Flow<Boolean> = authSessionDataStore.isLoggedInFlow
}
