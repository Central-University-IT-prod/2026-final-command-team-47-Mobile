package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prod.prodfinal.core.design.theme.BoardCellBorder
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun DeckSlot(
    card: Card?,
    modifier: Modifier = Modifier,
    onAddClick: (() -> Unit)? = null,
    onRemoveClick: ((Card) -> Unit)? = null
) {
    val shape = RoundedCornerShape(14.dp)

    if (card == null) {
        val strokeWidthPx = with(LocalDensity.current) { 2.dp.toPx() }
        val cornerRadiusPx = with(LocalDensity.current) { 14.dp.toPx() }
        Box(
            modifier = modifier
                .size(94.dp, 130.dp)
                .clip(shape)
                .drawBehind {
                    drawRoundRect(
                        color = BoardCellBorder.copy(alpha = 0.6f),
                        style = Stroke(
                            width = strokeWidthPx,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        ),
                        cornerRadius = CornerRadius(cornerRadiusPx)
                    )
                }
                .then(
                    if (onAddClick != null) Modifier.clickable { onAddClick() }
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Добавить карту",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    } else {
        val hasArtwork = !card.artworkUrl.isNullOrBlank()
        val slotShape = if (hasArtwork) RoundedCornerShape(0.dp) else shape
        Box(
            modifier = modifier
                .size(94.dp, 130.dp)
                .clip(slotShape)
                .then(
                    if (hasArtwork) Modifier
                    else Modifier
                        .background(card.rarity.toGradientColor().copy(alpha = 0.3f))
                        .border(
                            border = BorderStroke(1.dp, BoardCellBorder),
                            shape = shape
                        )
                )
        ) {
            if (hasArtwork) {
                CardArtwork(
                    artworkUrl = card.artworkUrl,
                    cardName = card.name,
                    rarity = card.rarity,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    shape = slotShape,
                    compact = true
                )
            } else {
                Text(
                    text = card.name,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (onRemoveClick != null) {
                IconButton(
                    onClick = { onRemoveClick(card) },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                        .padding(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Убрать",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private fun CardRarity.toGradientColor(): Color = when (this) {
    CardRarity.COMMON -> Color(0xFF2A2A2A)
    CardRarity.RARE -> Color(0xFF2A3E66)
    CardRarity.EPIC -> Color(0xFF3B2F66)
    CardRarity.LEGENDARY -> Color(0xFF66521C)
}

@Preview(showBackground = true)
@Composable
private fun DeckSlotEmptyPreview() {
    PRODFinalTheme {
        DeckSlot(card = null, onAddClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun DeckSlotFilledPreview() {
    PRODFinalTheme {
        DeckSlot(
            card = Card(
                id = "1",
                name = "Сбербанк",
                top = 8,
                bottom = 5,
                left = 6,
                right = 7,
                rarity = CardRarity.RARE
            ),
            onRemoveClick = {}
        )
    }
}
