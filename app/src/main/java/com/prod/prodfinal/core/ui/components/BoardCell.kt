package com.prod.prodfinal.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.BoardCellBorder
import com.prod.prodfinal.core.design.theme.EnemyRed
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import com.prod.prodfinal.domain.model.BoardCell as DomainBoardCell
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.domain.model.Element

enum class BoardCellState {
    Empty,
    Available,
    PlayerOwned,
    EnemyOwned
}

@Composable
fun BoardCell(
    cell: DomainBoardCell,
    playerId: Long,
    row: Int,
    col: Int,
    modifier: Modifier = Modifier,
    isAvailable: Boolean = false,
    isCaptured: Boolean = false,
    onClick: () -> Unit = {},
    onDropCard: ((Int, Int, String) -> Unit)? = null,
    cellBoundsMap: MutableMap<Pair<Int, Int>, androidx.compose.ui.geometry.Rect>? = null
) {
    val state = when {
        cell.card == null && isAvailable -> BoardCellState.Available
        cell.card == null -> BoardCellState.Empty
        cell.ownerId == playerId -> BoardCellState.PlayerOwned
        else -> BoardCellState.EnemyOwned
    }

    // Pulsing border for Available cells
    val infiniteTransition = rememberInfiniteTransition(label = "availablePulse")
    val availableBorderAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "availableBorderAlpha"
    )

    val borderColor = when (state) {
        BoardCellState.Empty -> BoardCellBorder
        BoardCellState.Available -> PrimaryYellow.copy(alpha = availableBorderAlpha)
        BoardCellState.PlayerOwned -> PrimaryYellow
        BoardCellState.EnemyOwned -> EnemyRed
    }

    val backgroundColor = when (state) {
        BoardCellState.Empty -> BoardBackground.copy(alpha = 0.3f)
        BoardCellState.Available -> BoardBackground.copy(alpha = 0.5f)
        BoardCellState.PlayerOwned -> BoardBackground
        BoardCellState.EnemyOwned -> BoardBackground
    }

    val shape = RoundedCornerShape(16.dp)
    val isClickable = cell.card == null

    var previousOwnerId by remember(row, col) { mutableStateOf(cell.ownerId) }
    var flashProgress by remember { mutableStateOf(0f) }
    val flashAnim by animateFloatAsState(flashProgress, animationSpec = tween(500), label = "flash")

    LaunchedEffect(cell.ownerId, row, col) {
        val prev = previousOwnerId
        if (prev != null && cell.ownerId != null && cell.ownerId != prev) {
            flashProgress = 1f
            delay(500)
            flashProgress = 0f
        }
        previousOwnerId = cell.ownerId
    }

    LaunchedEffect(isCaptured) {
        if (isCaptured) {
            flashProgress = 1f
            delay(500)
            flashProgress = 0f
        }
    }

    Box(
        modifier = modifier
            .size(110.dp)
            .then(
                if (cellBoundsMap != null && cell.card == null) {
                    Modifier.onGloballyPositioned { coordinates ->
                        cellBoundsMap[row to col] = coordinates.boundsInRoot()
                    }
                } else Modifier
            )
            .clickable(enabled = isClickable) { onClick() }
            .background(backgroundColor, shape)
            .border(2.dp, borderColor, shape)
    ) {
        val card = cell.card
        if (card == null && state == BoardCellState.Available) {
            Text(
                text = "+",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 28.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Light,
                color = PrimaryYellow.copy(alpha = availableBorderAlpha * 0.6f)
            )
        }
        if (card != null) {
            // On elemental cells, display values reduced by 1 (per elemental rules)
            val displayCard = if (cell.element != null) {
                card.copy(
                    top = (card.top - 1).coerceIn(1, 10),
                    bottom = (card.bottom - 1).coerceIn(1, 10),
                    left = (card.left - 1).coerceIn(1, 10),
                    right = (card.right - 1).coerceIn(1, 10)
                )
            } else card
            GameCard(
                card = displayCard,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                isOnBoard = true
            )
        }
        // Element badge: shown on empty cells prominently, and subtly when a card is placed
        val element = cell.element
        if (element != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
                    .background(elementColor(element).copy(alpha = if (card == null) 0.85f else 0.55f), RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = element.shortName,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
        if (flashAnim > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryYellow.copy(alpha = flashAnim * 0.5f), shape)
            )
        }
    }
}

private fun elementColor(element: Element): Color = when (element) {
    Element.FIRE    -> Color(0xFFE74C3C)
    Element.ICE     -> Color(0xFF74B9FF)
    Element.WIND    -> Color(0xFF55EFC4)
    Element.EARTH   -> Color(0xFF6C5CE7)
    Element.THUNDER -> Color(0xFFFDCB6E)
    Element.WATER   -> Color(0xFF0984E3)
    Element.HOLY    -> Color(0xFFFFF0A0)
    Element.POISON  -> Color(0xFF00B894)
}

@Preview(showBackground = true)
@Composable
private fun BoardCellEmptyPreview() {
    PRODFinalTheme {
        BoardCell(
            cell = DomainBoardCell(),
            playerId = 1L,
            row = 0,
            col = 0,
            isAvailable = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BoardCellAvailablePreview() {
    PRODFinalTheme {
        BoardCell(
            cell = DomainBoardCell(),
            playerId = 1L,
            row = 0,
            col = 0,
            isAvailable = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BoardCellPlayerOwnedPreview() {
    PRODFinalTheme {
        BoardCell(
            cell = DomainBoardCell(
                card = Card("1", "Сбербанк", 8, 5, 6, 7, CardRarity.RARE),
                ownerId = 1L
            ),
            playerId = 1L,
            row = 0,
            col = 0
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BoardCellEnemyOwnedPreview() {
    PRODFinalTheme {
        BoardCell(
            cell = DomainBoardCell(
                card = Card("2", "Яндекс", 9, 4, 5, 8, CardRarity.EPIC),
                ownerId = 2L
            ),
            playerId = 1L,
            row = 0,
            col = 0
        )
    }
}
