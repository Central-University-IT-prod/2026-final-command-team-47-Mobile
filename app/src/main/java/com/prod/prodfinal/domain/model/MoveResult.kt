package com.prod.prodfinal.domain.model

data class MoveResult(
    val updatedBoard: GameBoard,
    val capturedCells: List<Pair<Int, Int>>,
    val newPlayerScore: Int,
    val newEnemyScore: Int
)
