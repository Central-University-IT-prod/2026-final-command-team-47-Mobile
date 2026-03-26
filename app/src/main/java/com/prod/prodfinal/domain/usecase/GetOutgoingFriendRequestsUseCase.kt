package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.FriendRequest
import com.prod.prodfinal.domain.repository.FriendsRepository
import javax.inject.Inject

class GetOutgoingFriendRequestsUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(): List<FriendRequest> = repository.getOutgoingFriendRequests()
}
