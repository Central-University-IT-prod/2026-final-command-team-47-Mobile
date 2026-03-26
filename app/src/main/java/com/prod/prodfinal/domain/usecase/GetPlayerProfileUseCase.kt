package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPlayerProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    operator fun invoke(): Flow<Player> = repository.getProfile()
}
