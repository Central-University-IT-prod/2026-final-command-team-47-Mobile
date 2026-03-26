package com.prod.prodfinal.data.repository

import com.prod.prodfinal.core.cache.ApiCache
import com.prod.prodfinal.core.network.ApiErrorParser
import com.prod.prodfinal.core.network.ApiException
import com.prod.prodfinal.data.api.PlayerApi
import com.prod.prodfinal.data.api.dto.player.AddFriendRequestDto
import com.prod.prodfinal.data.api.dto.player.FriendDto
import com.prod.prodfinal.data.api.dto.player.FriendProfileResponseDto
import com.prod.prodfinal.data.api.dto.player.FriendRequestDto
import com.prod.prodfinal.data.api.dto.player.toDomain
import com.prod.prodfinal.data.api.dto.player.toPlayer
import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.model.FriendRequestDirection
import com.prod.prodfinal.domain.repository.FriendsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RealFriendsRepositoryImpl @Inject constructor(
    private val playerApi: PlayerApi,
    private val apiCache: ApiCache
) : FriendsRepository {

    private val _friends = MutableStateFlow<List<Friend>>(emptyList())

    override fun getFriends(): Flow<List<Friend>> = _friends.asStateFlow()

    override suspend fun refresh() {
        apiCache.invalidate(ApiCache.KEY_FRIENDS)
        apiCache.invalidate(ApiCache.KEY_FRIEND_REQUESTS)
        runCatching { playerApi.getFriends() }
            .onSuccess { list ->
                apiCache.put(ApiCache.KEY_FRIENDS, list)
                _friends.value = list.map { it.toDomain() }
            }
    }

    override suspend fun addFriend(username: String) {
        try {
            playerApi.addFriend(AddFriendRequestDto(username))
            apiCache.invalidate(ApiCache.KEY_FRIENDS)
            // API returns FriendRequestResponse — we sent a request, not added a friend yet
        } catch (e: HttpException) {
            throw ApiException(ApiErrorParser.parseMessage(e))
        } catch (e: Exception) {
            throw ApiException(com.prod.prodfinal.core.util.ErrorMapper.mapNetworkError(e))
        }
    }

    override suspend fun removeFriend(userId: String) {
        playerApi.removeFriend(userId)
        apiCache.invalidate(ApiCache.KEY_FRIENDS)
        apiCache.invalidate(ApiCache.keyFriendProfile(userId))
        _friends.update { current -> current.filter { it.userId != userId } }
    }

    override suspend fun getOutgoingFriendRequests(): List<com.prod.prodfinal.domain.model.FriendRequest> {
        // User Service API has no /sent endpoint; return empty
        return emptyList()
    }

    override suspend fun getIncomingFriendRequests(): List<com.prod.prodfinal.domain.model.FriendRequest> {
        val cached = apiCache.get<List<FriendRequestDto>>(ApiCache.KEY_FRIEND_REQUESTS)
        if (cached != null) {
            return cached.map { it.toDomain(FriendRequestDirection.INCOMING) }
        }
        return runCatching {
            val list = playerApi.getIncomingFriendRequests()
            apiCache.put(ApiCache.KEY_FRIEND_REQUESTS, list)
            list.map { it.toDomain(FriendRequestDirection.INCOMING) }
        }.getOrElse { emptyList() }
    }

    override suspend fun acceptFriendRequest(requesterId: String) {
        try {
            val newFriend = playerApi.acceptFriendRequest(requesterId).toDomain()
            apiCache.invalidate(ApiCache.KEY_FRIENDS)
            apiCache.invalidate(ApiCache.KEY_FRIEND_REQUESTS)
            _friends.update { current -> current + newFriend }
        } catch (e: HttpException) {
            throw ApiException(ApiErrorParser.parseMessage(e))
        } catch (e: Exception) {
            throw ApiException(com.prod.prodfinal.core.util.ErrorMapper.mapNetworkError(e))
        }
    }

    override suspend fun rejectFriendRequest(requesterId: String) {
        try {
            playerApi.rejectFriendRequest(requesterId)
            apiCache.invalidate(ApiCache.KEY_FRIEND_REQUESTS)
        } catch (e: HttpException) {
            throw ApiException(ApiErrorParser.parseMessage(e))
        } catch (e: Exception) {
            throw ApiException(com.prod.prodfinal.core.util.ErrorMapper.mapNetworkError(e))
        }
    }

    override suspend fun getFriendProfile(userId: String): com.prod.prodfinal.domain.model.Player? {
        val cacheKey = ApiCache.keyFriendProfile(userId)
        val cached = apiCache.get<FriendProfileResponseDto>(cacheKey)
        if (cached != null) {
            return cached.toPlayer()
        }
        return try {
            val dto = playerApi.getFriendProfile(userId)
            apiCache.put(cacheKey, dto)
            dto.toPlayer()
        } catch (e: HttpException) {
            throw ApiException(ApiErrorParser.parseMessage(e))
        } catch (e: Exception) {
            throw ApiException(com.prod.prodfinal.core.util.ErrorMapper.mapNetworkError(e))
        }
    }
}
