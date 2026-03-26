package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.FriendsRepository
import javax.inject.Inject

class RemoveFriendUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(userId: String) = repository.removeFriend(userId)
}
