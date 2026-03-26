package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.tooling.preview.Preview
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun PlayerHand(
    cards: List<Card>,
    selectedCardId: String?,
    modifier: Modifier = Modifier,
    onCardClick: (Card) -> Unit,
    isDraggable: Boolean = false,
    draggingCardId: String? = null,
    cardBoundsMap: MutableMap<String, androidx.compose.ui.geometry.Rect>? = null,
    onDragStart: ((String, Offset) -> Unit)? = null,
    onDrag: ((Offset) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    interactionEnabled: Boolean = true
) {
    LazyRow(
        modifier = modifier.height(190.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(cards, key = { it.id }) { card ->
            val isDraggingThis = card.id == draggingCardId
            Box(modifier = Modifier.zIndex(if (isDraggingThis) 10f else 1f)) {
            val cardModifier = Modifier
                .height(190.dp)
                .aspectRatio(0.72f)
                .alpha(if (interactionEnabled) 1f else 0.4f)
                .then(
                    if (cardBoundsMap != null) {
                        Modifier.onGloballyPositioned { coordinates ->
                            cardBoundsMap[card.id] = coordinates.boundsInRoot()
                        }
                    } else Modifier
                )
                .then(
                    if (interactionEnabled && isDraggable && onDragStart != null && onDrag != null && onDragEnd != null) {
                        Modifier
                            .pointerInput(card.id) {
                                detectTapGestures(onTap = { onCardClick(card) })
                            }
                            .pointerInput(card.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { offset ->
                                        val bounds = cardBoundsMap?.get(card.id)
                                        if (bounds != null) {
                                            onDragStart(card.id, bounds.topLeft + offset)
                                        }
                                    },
                                    onDrag = { _, dragAmount ->
                                        onDrag(dragAmount)
                                    },
                                    onDragEnd = {
                                        onDragEnd()
                                    }
                                )
                            }
                    } else Modifier
                )
                .then(
                    if (draggingCardId != null && card.id == draggingCardId) {
                        Modifier.graphicsLayer { alpha = 0.4f }
                    } else Modifier
                )
            GameCard(
                card = card,
                modifier = cardModifier,
                isSelected = card.id == selectedCardId && card.id != draggingCardId && interactionEnabled,
                onClick = if (!interactionEnabled || isDraggable) null else { { onCardClick(card) } },
                compact = true
            )
            } // end zIndex Box
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayerHandPreview() {
    PRODFinalTheme {
        PlayerHand(
            cards = listOf(
                Card("1", "Сбербанк", 8, 5, 6, 7, CardRarity.RARE),
                Card("2", "Яндекс", 9, 4, 5, 8, CardRarity.EPIC),
                Card("3", "Тинькофф", 7, 6, 5, 7, CardRarity.COMMON)
            ),
            selectedCardId = "2",
            onCardClick = {}
        )
    }
}
