package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.repository.FriendsRepository
import javax.inject.Inject

class GetFriendProfileUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(userId: String): Player? = repository.getFriendProfile(userId)
}
