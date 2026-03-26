package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.domain.model.BoardCell
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.GameBoard as DomainGameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun GameBoard(
    board: DomainGameBoard,
    matchState: MatchState,
    selectedCardId: String?,
    modifier: Modifier = Modifier,
    capturedCells: Set<Pair<Int, Int>> = emptySet(),
    onCellClick: (Int, Int) -> Unit,
    onDropCard: ((Int, Int, String) -> Unit)? = null,
    cellBoundsMap: MutableMap<Pair<Int, Int>, androidx.compose.ui.geometry.Rect>? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF1E2E50), Color(0xFF121E38), BoardBackground),
                        radius = 600f
                    )
                )
                .border(1.dp, PrimaryYellow.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
        ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (col in 0..2) {
                        val cell = board.getCell(row, col)
                        val isAvailable = selectedCardId != null && board.isEmpty(row, col)

                        key(row, col) {
                        BoardCell(
                            cell = cell,
                            playerId = matchState.playerId,
                            row = row,
                            col = col,
                            isAvailable = isAvailable,
                            isCaptured = (row to col) in capturedCells,
                            onClick = { onCellClick(row, col) },
                            onDropCard = onDropCard,
                            cellBoundsMap = cellBoundsMap
                        )
                        }
                    }
                }
            }
        }
        } // Box
    }
}

@Preview(showBackground = true)
@Composable
private fun GameBoardPreview() {
    PRODFinalTheme {
        val board = DomainGameBoard(
            cells = List(3) { row ->
                List(3) { col ->
                    if (row == 1 && col == 1) {
                        BoardCell(
                            card = Card("1", "Сбербанк", 8, 5, 6, 7, CardRarity.RARE),
                            ownerId = 1L
                        )
                    } else BoardCell()
                }
            }
        )
        val matchState = MatchState(
            matchId = 1L,
            matchIdRaw = "preview-1",
            board = board,
            currentTurn = 1L,
            playerId = 1L,
            opponentId = 2L,
            opponentName = "Соперник",
            playerScore = 1,
            enemyScore = 0,
            status = MatchStatus.IN_PROGRESS,
            playerHand = emptyList(),
            opponentHandSize = 5
        )
        GameBoard(
            board = board,
            matchState = matchState,
            selectedCardId = "card1",
            onCellClick = { _, _ -> }
        )
    }
}
