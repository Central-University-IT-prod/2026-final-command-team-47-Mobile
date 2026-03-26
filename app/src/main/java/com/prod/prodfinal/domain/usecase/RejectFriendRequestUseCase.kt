package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.FriendsRepository
import javax.inject.Inject

class RejectFriendRequestUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(requesterId: String) = repository.rejectFriendRequest(requesterId)
}
