package com.prod.prodfinal.domain.model

data class Progress(
    val level: Int,
    val experience: Int,
    val experienceToNext: Int,
    val totalMatches: Int,
    val winRate: Float,
    val currentStreak: Int,
    val achievements: List<Achievement>
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean
)
