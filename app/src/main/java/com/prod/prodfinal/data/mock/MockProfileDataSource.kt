package com.prod.prodfinal.data.mock

import com.prod.prodfinal.domain.model.Achievement
import com.prod.prodfinal.domain.model.Player
import com.prod.prodfinal.domain.model.Progress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockProfileDataSource @Inject constructor() {

    private val _player = MutableStateFlow(
        Player(
            id = "1",
            username = "CardMaster",
            avatarUrl = "https://i.pravatar.cc/150?img=3",
            rank = 5,
            rankTitle = "Золото",
            rating = 1250,
            wins = 28,
            losses = 14,
            winRate = 28f / (28 + 14),
            totalCards = 35,
            coins = 1500,
            matchesPlayed = 42
        )
    )

    private val mockProgress = Progress(
        level = 5,
        experience = 750,
        experienceToNext = 1000,
        totalMatches = 42,
        winRate = 0.67f,
        currentStreak = 3,
        achievements = listOf(
            Achievement("first_win", "Первая победа", "Выиграйте первый матч", isCompleted = true),
            Achievement("collector", "Коллекционер", "Соберите 50 карт", isCompleted = false),
            Achievement("deck_master", "Мастер колоды", "Создайте 3 колоды", isCompleted = false),
            Achievement("legend", "Легенда", "Достигните 10 ранга", isCompleted = false)
        )
    )

    fun getProfile(): Flow<Player> = _player.asStateFlow()

    fun getProgress(): Flow<Progress> = flowOf(mockProgress)

    /** Called after a match ends to update rating and coin balance in memory. */
    fun updateAfterMatch(ratingChange: Int, coinsReward: Int) {
        _player.value = _player.value.let { p ->
            p.copy(
                rating = maxOf(0, p.rating + ratingChange),
                coins = p.coins + coinsReward,
                wins = if (ratingChange > 0) p.wins + 1 else p.wins,
                losses = if (ratingChange < 0) p.losses + 1 else p.losses,
                matchesPlayed = p.matchesPlayed + 1
            )
        }
    }
}
