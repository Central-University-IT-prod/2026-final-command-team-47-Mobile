package com.prod.prodfinal.data.api.dto

import com.prod.prodfinal.domain.model.BoardCell
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.Element
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchResultVerdict
import com.prod.prodfinal.domain.model.MatchStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MatchmakingResponseDto(
    @SerialName("status") val status: String,
    @SerialName("matchId") val matchId: String? = null,
    @SerialName("message") val message: String? = null
)

@Serializable
data class MatchResponseDto(
    @SerialName("id") val id: String,
    @SerialName("player1Id") val player1Id: String,
    @SerialName("player2Id") val player2Id: String? = null,
    @SerialName("status") val status: String,
    @SerialName("currentTurn") val currentTurn: String? = null,
    @SerialName("moves") val moves: List<MoveDto> = emptyList(),
    @SerialName("result") val result: String? = null,
    @SerialName("startedAt") val startedAt: String? = null,
    @SerialName("finishedAt") val finishedAt: String? = null,
    @SerialName("createdAt") val createdAt: String,
    /** Elemental rule: list of {position, element} for cells that have elemental affinity. (Legacy format) */
    @SerialName("elementalCells") val elementalCells: List<ElementalCellDto> = emptyList(),
    @SerialName("ruleMode") val ruleMode: String? = null,
    /** Elemental rule: object {"0":"FIRE","4":"ICE",...} — position (string) to element. (OpenAPI format) */
    @SerialName("boardElements") val boardElements: Map<String, String> = emptyMap(),
    @SerialName("modifiers") val modifiers: List<String> = emptyList()
)

@Serializable
data class ElementalCellDto(
    @SerialName("position") val position: Int,
    @SerialName("element") val element: String
)

@Serializable
data class MoveCardDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String? = null,
    @SerialName("top") val top: Int,
    @SerialName("bottom") val bottom: Int,
    @SerialName("left") val left: Int,
    @SerialName("right") val right: Int,
    @SerialName("rarity") val rarity: String? = null
)

@Serializable
data class MoveDto(
    @SerialName("playerId") val playerId: String,
    @SerialName("cardId") val cardId: String,
    @SerialName("position") val position: Int,
    @SerialName("timestamp") val timestamp: String,
    @SerialName("cardTop") val cardTop: Int? = null,
    @SerialName("cardBottom") val cardBottom: Int? = null,
    @SerialName("cardLeft") val cardLeft: Int? = null,
    @SerialName("cardRight") val cardRight: Int? = null,
    @SerialName("cardRarity") val cardRarity: String? = null,
    @SerialName("cardName") val cardName: String? = null,
    @SerialName("card") val card: MoveCardDto? = null
)

@Serializable
data class HealthResponseDto(
    @SerialName("status") val status: String,
    @SerialName("database") val database: Boolean = true,
    @SerialName("redis") val redis: Boolean = true,
    @SerialName("queueSize") val queueSize: Int = 0,
    @SerialName("timestamp") val timestamp: String = ""
)

/**
 * Convert backend response to domain MatchState.
 * @param currentPlayerId UUID of the current player
 * @param cardLookup optional lookup by cardId to populate real card stats;
 *                   without it cards would have 0/0/0/0 stats.
 * @param playerDeckCards initial deck (5 cards) sent when finding match; used to compute
 *                        playerHand = deck minus already-played cards.
 */
fun MatchResponseDto.toDomain(
    currentPlayerId: String,
    cardLookup: ((String) -> Card?)? = null,
    playerDeckCards: List<Card> = emptyList()
): MatchState {
    // Build elemental board cells from elementalCells (legacy) or boardElements (OpenAPI)
    val elementalMap = buildMap<Int, Element?> {
        elementalCells.forEach { ec ->
            put(ec.position, runCatching { Element.valueOf(ec.element) }.getOrNull())
        }
        boardElements.forEach { (posStr, elementStr) ->
            val pos = posStr.toIntOrNull() ?: return@forEach
            if (!contains(pos)) {
                put(pos, runCatching { Element.valueOf(elementStr) }.getOrNull())
            }
        }
    }
    val cells = MutableList(3) { row ->
        MutableList(3) { col ->
            BoardCell(element = elementalMap[row * 3 + col])
        }
    }

    // Backend may return duplicate moves; keep last per position
    val uniqueMoves = moves.groupBy { it.position }.mapValues { it.value.last() }.values.sortedBy { it.position }

    uniqueMoves.forEach { move ->
        val row = move.position / 3
        val col = move.position % 3
        if (row in 0..2 && col in 0..2) {
            val card = when {
                move.cardTop != null -> {
                    // Flat card stats (legacy)
                    Card(
                        id = move.cardId,
                        name = move.cardName ?: move.cardId,
                        top = move.cardTop!!,
                        bottom = move.cardBottom ?: 1,
                        left = move.cardLeft ?: 1,
                        right = move.cardRight ?: 1,
                        rarity = runCatching { CardRarity.valueOf(move.cardRarity ?: "COMMON") }
                            .getOrDefault(CardRarity.COMMON),
                        isLocked = false
                    )
                }
                move.card != null -> {
                    // Nested card object (current API format)
                    val c = move.card!!
                    Card(
                        id = c.id,
                        name = c.name ?: c.id,
                        top = c.top,
                        bottom = c.bottom,
                        left = c.left,
                        right = c.right,
                        rarity = runCatching { CardRarity.valueOf(c.rarity ?: "COMMON") }
                            .getOrDefault(CardRarity.COMMON),
                        isLocked = false
                    )
                }
                else -> {
                    // Fallback: look up in local catalog, or use zeroed stub
                    cardLookup?.invoke(move.cardId) ?: Card(
                        id = move.cardId,
                        name = move.cardId,
                        top = 1, bottom = 1, left = 1, right = 1,
                        rarity = CardRarity.COMMON
                    )
                }
            }
            cells[row][col] = BoardCell(
                card = card,
                ownerId = move.playerId.toLongOrNull() ?: move.playerId.hashCode().toLong(),
                element = cells[row][col].element
            )
        }
    }

    val isPlayer1 = player1Id == currentPlayerId
    val opponentId = if (isPlayer1) player2Id ?: "" else player1Id
    val playerLongId = currentPlayerId.toLongOrNull() ?: currentPlayerId.hashCode().toLong()
    val opponentLongId = opponentId.toLongOrNull() ?: opponentId.hashCode().toLong()

    var matchStatus = when (status) {
        "FINISHED", "CANCELED" -> MatchStatus.FINISHED
        "IN_PROGRESS", "STARTED" -> MatchStatus.IN_PROGRESS
        else -> MatchStatus.SEARCHING
    }
    if (uniqueMoves.size == 9) matchStatus = MatchStatus.FINISHED

    // Compute playerHand: deck minus cards already played by current player
    // Use deck cards directly — they already have correct stats from catalog (8083)
    val playedCardIds = uniqueMoves
        .filter { it.playerId == currentPlayerId }
        .map { it.cardId }
        .toSet()
    val playerHand = playerDeckCards.filter { it.id !in playedCardIds }

    // PvP: isMyTurn when backend says currentTurn == currentPlayerId
    val isMyTurn = matchStatus == MatchStatus.IN_PROGRESS &&
        (currentTurn == null || currentTurn == currentPlayerId)

    val board = GameBoard(cells.map { it.toList() })
    // Score = cells controlled (by ownerId). Fallback to move count if board empty.
    val playerScore = board.cells.flatten().count { it.ownerId == playerLongId }
        .takeIf { it > 0 } ?: uniqueMoves.count { it.playerId == currentPlayerId }
    val enemyScore = board.cells.flatten().count { it.ownerId == opponentLongId }
        .takeIf { it > 0 } ?: uniqueMoves.count { it.playerId != currentPlayerId }

    val resultVerdict = when (result) {
        "PLAYER1_WIN" -> MatchResultVerdict.PLAYER1_WIN
        "PLAYER2_WIN" -> MatchResultVerdict.PLAYER2_WIN
        "DRAW" -> MatchResultVerdict.DRAW
        else -> null
    }

    return MatchState(
        matchId = id.toLongOrNull() ?: id.hashCode().toLong(),
        matchIdRaw = id,
        board = board,
        currentTurn = currentTurn?.toLongOrNull() ?: playerLongId,
        playerId = playerLongId,
        opponentId = opponentLongId,
        opponentName = "Opponent",
        playerScore = playerScore,
        enemyScore = enemyScore,
        status = matchStatus,
        playerHand = playerHand,
        opponentHandSize = maxOf(0, 5 - uniqueMoves.count { it.playerId != currentPlayerId }),
        isMyTurn = isMyTurn,
        isElemental = elementalCells.isNotEmpty() || boardElements.isNotEmpty() || ruleMode.equals("elemental", ignoreCase = true) || modifiers.any { it.equals("ELEMENTAL", ignoreCase = true) },
        activeModifiers = modifiers,
        resultVerdict = resultVerdict,
        isCurrentPlayerPlayer1 = isPlayer1
    )
}
