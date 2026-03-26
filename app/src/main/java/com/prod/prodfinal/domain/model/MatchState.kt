package com.prod.prodfinal.domain.model

/** Server verdict: PLAYER1_WIN, PLAYER2_WIN, DRAW. Null when match not finished. */
enum class MatchResultVerdict { PLAYER1_WIN, PLAYER2_WIN, DRAW }

data class MatchState(
    val matchId: Long,
    /** Raw UUID string for API calls (makeMove, cancelMatch, etc.). */
    val matchIdRaw: String,
    val board: GameBoard,
    val currentTurn: Long,
    val playerId: Long,
    val opponentId: Long,
    val opponentName: String,
    val playerScore: Int,
    val enemyScore: Int,
    val status: MatchStatus,
    val playerHand: List<Card>,
    val opponentHandSize: Int,
    /** True when it's the current player's turn (PvP: from backend; Bot: always when IN_PROGRESS). */
    val isMyTurn: Boolean = true,
    /** True when the Elemental rule is active: board cells have elemental affinities. */
    val isElemental: Boolean = false,
    /** Active modifiers from backend (PLUS, COMBO, ELEMENTAL). */
    val activeModifiers: List<String> = emptyList(),
    /** Server verdict when status is FINISHED; null otherwise. */
    val resultVerdict: MatchResultVerdict? = null,
    /** True when current player is player1 (from API player1Id). Used for resultVerdict interpretation. */
    val isCurrentPlayerPlayer1: Boolean = true
)
