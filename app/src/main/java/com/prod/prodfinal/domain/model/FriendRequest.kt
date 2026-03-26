package com.prod.prodfinal.domain.model

/**
 * Represents a friend request — incoming (sent to me). API uses requesterId (UUID) for accept/reject.
 */
data class FriendRequest(
    val requesterId: String,
    val username: String,
    val avatarUrl: String,
    val direction: FriendRequestDirection
)

enum class FriendRequestDirection {
    OUTGOING,  // Request I sent
    INCOMING   // Request sent to me
}
