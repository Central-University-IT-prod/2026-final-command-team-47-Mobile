package com.prod.prodfinal.domain.model

data class Friend(
    val id: Long,
    val userId: String,
    val username: String,
    val avatarUrl: String,
    val status: FriendStatus
)

enum class FriendStatus {
    ONLINE,
    OFFLINE,
    IN_GAME
}
