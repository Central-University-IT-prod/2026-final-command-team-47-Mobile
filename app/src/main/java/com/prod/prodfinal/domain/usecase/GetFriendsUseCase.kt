package com.prod.prodfinal.domain.usecase

import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.repository.FriendsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFriendsUseCase @Inject constructor(
    private val repository: FriendsRepository
) {
    operator fun invoke(): Flow<List<Friend>> = repository.getFriends()
    suspend fun refresh() = repository.refresh()
}
