package com.prod.prodfinal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.prod.prodfinal.domain.model.Player

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Long,
    val username: String,
    val avatarUrl: String,
    val rank: Int,
    val rankTitle: String,
    val rating: Int,
    val wins: Int,
    val losses: Int,
    val totalCards: Int,
    val coins: Int,
    val matchesPlayed: Int
) {
    fun toDomain(): Player = Player(
        id = id.toString(),
        username = username,
        avatarUrl = avatarUrl,
        rank = rank,
        rankTitle = rankTitle,
        rating = rating,
        wins = wins,
        losses = losses,
        winRate = if (wins + losses > 0) wins.toFloat() / (wins + losses) else 0f,
        totalCards = totalCards,
        coins = coins,
        matchesPlayed = matchesPlayed
    )

    companion object {
        fun fromDomain(player: Player): PlayerEntity = PlayerEntity(
            id = player.id.toLongOrNull() ?: 0L,
            username = player.username,
            avatarUrl = player.avatarUrl,
            rank = player.rank,
            rankTitle = player.rankTitle,
            rating = player.rating,
            wins = player.wins,
            losses = player.losses,
            totalCards = player.totalCards,
            coins = player.coins,
            matchesPlayed = player.matchesPlayed
        )
    }
}
