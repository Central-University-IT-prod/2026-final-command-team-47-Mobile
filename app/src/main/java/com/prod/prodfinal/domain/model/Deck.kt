package com.prod.prodfinal.domain.model

data class Deck(
    val id: String,
    val name: String,
    val cards: List<Card>,
    val isActive: Boolean = false
)
