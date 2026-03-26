package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prod.prodfinal.core.ui.components.CardArtwork
import com.prod.prodfinal.core.design.theme.CardCommon
import com.prod.prodfinal.core.design.theme.CardEpic
import com.prod.prodfinal.core.design.theme.CardLegendary
import com.prod.prodfinal.core.design.theme.CardRare
import com.prod.prodfinal.domain.model.Card as GameCard
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun CardView(
    card: GameCard,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val hasArtwork = !card.artworkUrl.isNullOrBlank()
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val cardShape = if (hasArtwork) RoundedCornerShape(0.dp) else MaterialTheme.shapes.medium

    Card(
        modifier = modifier
            .aspectRatio(if (hasArtwork) 0.72f else 0.7f)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = borderColor,
                shape = cardShape
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        if (hasArtwork) {
            Box(modifier = Modifier.fillMaxSize()) {
                CardArtwork(
                    artworkUrl = card.artworkUrl,
                    cardName = card.name,
                    rarity = card.rarity,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    shape = RoundedCornerShape(0.dp)
                )
            }
        } else {
            val rarityColor = card.rarity.toColor()
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    CardArtwork(
                        artworkUrl = card.artworkUrl,
                        cardName = card.name,
                        rarity = card.rarity,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        shape = MaterialTheme.shapes.medium
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .background(
                                color = rarityColor.copy(alpha = 0.85f),
                                shape = MaterialTheme.shapes.small
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = card.rarity.name.first().toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    SideValuesOverlay(card)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = card.rarity.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = rarityColor
                    )
                }
            }
        }
    }
}

@Composable
private fun SideValuesOverlay(card: GameCard) {
    Box(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "${card.top}",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp),
            fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center
        )
        Text(
            text = "${card.bottom}",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp),
            fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center
        )
        Text(
            text = "${card.left}",
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp),
            fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center
        )
        Text(
            text = "${card.right}",
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp),
            fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CardViewCompact(
    card: GameCard,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val hasArtwork = !card.artworkUrl.isNullOrBlank()
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val cardShape = if (hasArtwork) RoundedCornerShape(0.dp) else MaterialTheme.shapes.small

    Card(
        modifier = modifier
            .then(if (hasArtwork) Modifier.aspectRatio(0.72f) else Modifier)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = borderColor,
                shape = cardShape
            ),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (hasArtwork) {
            Box(modifier = Modifier.fillMaxSize()) {
                CardArtwork(
                    artworkUrl = card.artworkUrl,
                    cardName = card.name,
                    rarity = card.rarity,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    shape = RoundedCornerShape(0.dp),
                    compact = true
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SideValueChip("${card.top}")
                    SideValueChip("${card.right}")
                    SideValueChip("${card.bottom}")
                    SideValueChip("${card.left}")
                }
            }
        }
    }
}

@Composable
private fun SideValueChip(value: String) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                shape = MaterialTheme.shapes.small
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

fun CardRarity.toColor(): Color = when (this) {
    CardRarity.COMMON -> CardCommon
    CardRarity.RARE -> CardRare
    CardRarity.EPIC -> CardEpic
    CardRarity.LEGENDARY -> CardLegendary
}

