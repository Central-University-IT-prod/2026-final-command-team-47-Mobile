package com.prod.prodfinal.data.api.dto.player

import com.prod.prodfinal.domain.model.Friend
import com.prod.prodfinal.domain.model.FriendRequest
import com.prod.prodfinal.domain.model.FriendRequestDirection
import com.prod.prodfinal.domain.model.FriendStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** User Service API: FriendRequestResponse — requesterId, requesterUsername, requesterAvatarUrl */
@Serializable
data class FriendRequestDto(
    @SerialName("requesterId") val requesterId: String,
    @SerialName("requesterUsername") val requesterUsername: String,
    @SerialName("requesterAvatarUrl") val requesterAvatarUrl: String? = null,
    @SerialName("requestedAt") val requestedAt: String? = null
)

fun FriendRequestDto.toDomain(direction: FriendRequestDirection): FriendRequest = FriendRequest(
    requesterId = requesterId,
    username = requesterUsername,
    avatarUrl = requesterAvatarUrl ?: "",
    direction = direction
)

/** User Service API: FriendResponse — userId (UUID), username, avatarUrl, status */
@Serializable
data class FriendDto(
    @SerialName("userId") val userId: String,
    @SerialName("username") val username: String,
    @SerialName("avatarUrl") val avatarUrl: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("id") val id: Long? = null
)

@Serializable
data class AddFriendRequestDto(
    @SerialName("username") val username: String
)

fun FriendDto.toDomain(): Friend = Friend(
    id = id ?: userId.hashCode().toLong().and(0x7FFFFFFFL),
    userId = userId,
    username = username,
    avatarUrl = avatarUrl ?: "",
    status = when (status?.uppercase()) {
        "ONLINE"  -> FriendStatus.ONLINE
        "IN_GAME" -> FriendStatus.IN_GAME
        else      -> FriendStatus.OFFLINE
    }
)
