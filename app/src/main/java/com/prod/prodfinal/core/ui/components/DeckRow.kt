package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun DeckCardsRow(
    deckCards: List<Card>,
    modifier: Modifier = Modifier,
    onAddClick: (() -> Unit)? = null,
    onRemoveClick: ((Card) -> Unit)? = null
) {
    val slots = (0 until 5).map { index -> deckCards.getOrNull(index) }
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        itemsIndexed(slots, key = { index, card -> card?.id ?: "empty_$index" }) { _, card ->
            DeckSlot(
                card = card,
                onAddClick = if (card == null) onAddClick else null,
                onRemoveClick = if (card != null) onRemoveClick else null
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckCardsRowPreview() {
    PRODFinalTheme {
        DeckCardsRow(
            deckCards = listOf(
                Card("1", "Сбербанк", 8, 5, 6, 7, CardRarity.RARE),
                Card("2", "Яндекс", 9, 4, 5, 8, CardRarity.EPIC)
            ),
            onAddClick = {},
            onRemoveClick = {}
        )
    }
}
