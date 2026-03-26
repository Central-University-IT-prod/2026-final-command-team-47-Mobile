package com.prod.prodfinal.domain.model

data class BoosterPack(
    val id: String,
    val name: String,
    val price: Int,
    val dropProbabilities: Map<CardRarity, Float>
)
