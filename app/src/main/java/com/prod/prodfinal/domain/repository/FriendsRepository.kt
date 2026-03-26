package com.prod.prodfinal.domain.repository

import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.model.FriendRequest
import kotlinx.coroutines.flow.Flow

interface FriendsRepository {
    fun getFriends(): Flow<List<Friend>>
    suspend fun addFriend(username: String)
    suspend fun removeFriend(userId: String)
    /** Fetches the latest friends list from the network; no-op in mock implementations. */
    suspend fun refresh() {}

    /** Outgoing friend requests (sent by me). */
    suspend fun getOutgoingFriendRequests(): List<FriendRequest>

    /** Incoming friend requests (sent to me). */
    suspend fun getIncomingFriendRequests(): List<FriendRequest>

    /** Accept an incoming friend request (requesterId = UUID of user who sent the request). */
    suspend fun acceptFriendRequest(requesterId: String)

    /** Reject an incoming friend request. */
    suspend fun rejectFriendRequest(requesterId: String)

    /** Get friend profile (userId = friend's userId from API). */
    suspend fun getFriendProfile(userId: String): com.prod.prodfinal.domain.model.Player?
}
