package com.prod.prodfinal.domain.usecase.auth

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.data.repository.CardsRefreshTrigger
import com.prod.prodfinal.domain.repository.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val apiCache: ApiCache,
    private val cardsRefreshTrigger: CardsRefreshTrigger
) {
    suspend operator fun invoke() {
        authRepository.logout()
        apiCache.invalidateAll()
        cardsRefreshTrigger.emit()
    }
}
