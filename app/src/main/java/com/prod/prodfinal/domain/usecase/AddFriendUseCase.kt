package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.repository.FriendsRepository
import javax.inject.Inject

class AddFriendUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    suspend operator fun invoke(username: String) = repository.addFriend(username)
}
