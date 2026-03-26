package com.prod.prodfinal.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.domain.model.Card

@Composable
fun CollectionGrid(
    cards: List<Card>,
    modifier: Modifier = Modifier,
    onCardClick: (Card) -> Unit
) {
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(cards, key = { _, card -> card.id }) { index, card ->
            val delayMillis = minOf(index * 40, 400)
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(animationSpec = tween(durationMillis = 200, delayMillis = delayMillis)) +
                        scaleIn(animationSpec = tween(durationMillis = 200, delayMillis = delayMillis), initialScale = 0.8f)
            ) {
                GameCard(
                    card = card,
                    onClick = { onCardClick(card) }
                )
            }
        }
    }
}
