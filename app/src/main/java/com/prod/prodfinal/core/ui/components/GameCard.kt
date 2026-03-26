package com.prod.prodfinal.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import com.prod.prodfinal.core.ui.components.CardArtwork
import com.prod.prodfinal.core.design.theme.CardGradientCommonEnd
import com.prod.prodfinal.core.design.theme.RarityBadgeEpic
import com.prod.prodfinal.core.design.theme.RarityBadgeLegendary
import com.prod.prodfinal.core.design.theme.RarityBadgeRare
import com.prod.prodfinal.core.design.theme.CardGradientCommonStart
import com.prod.prodfinal.core.design.theme.CardGradientEpicEnd
import com.prod.prodfinal.core.design.theme.CardGradientEpicStart
import com.prod.prodfinal.core.design.theme.CardGradientLegendaryEnd
import com.prod.prodfinal.core.design.theme.CardGradientLegendaryStart
import com.prod.prodfinal.core.design.theme.CardGradientRareEnd
import com.prod.prodfinal.core.design.theme.CardGradientRareStart
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.domain.model.Card as DomainCard
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun GameCard(
    card: DomainCard,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    compact: Boolean = false,
    isOnBoard: Boolean = false
) {
    val hasArtwork = !card.artworkUrl.isNullOrBlank()
    if (hasArtwork) {
        GameCardArtworkOnly(
            card = card,
            modifier = modifier,
            isSelected = isSelected,
            onClick = onClick,
            compact = compact,
            isOnBoard = isOnBoard
        )
        return
    }
    GameCardWithStats(
        card = card,
        modifier = modifier,
        isSelected = isSelected,
        onClick = onClick,
        compact = compact,
        isOnBoard = isOnBoard
    )
}

@Composable
private fun GameCardArtworkOnly(
    card: DomainCard,
    modifier: Modifier,
    isSelected: Boolean,
    onClick: (() -> Unit)?,
    compact: Boolean,
    isOnBoard: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = tween(150)
    )
    val cardModifier = modifier
        .then(
            when {
                isOnBoard -> Modifier
                compact -> Modifier
                else -> Modifier.aspectRatio(0.72f)
            }
        )
        .scale(scale)
        .then(if (onClick != null && !card.isLocked) Modifier.clickable { onClick() } else Modifier)
        .then(
            if (isSelected) Modifier.border(3.dp, PrimaryYellow, RoundedCornerShape(0.dp))
            else Modifier
        )
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(0.dp))
        ) {
            CardArtwork(
                artworkUrl = card.artworkUrl,
                cardName = card.name,
                rarity = card.rarity,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                shape = RoundedCornerShape(0.dp)
            )
            if (card.isLocked) {
                LockedOverlay(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun GameCardWithStats(
    card: DomainCard,
    modifier: Modifier,
    isSelected: Boolean,
    onClick: (() -> Unit)?,
    compact: Boolean,
    isOnBoard: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = tween(150)
    )
    val offsetY by animateFloatAsState(
        targetValue = if (isSelected && !compact && !isOnBoard) -14f else 0f,
        animationSpec = tween(150)
    )

    val numberSize = when {
        isOnBoard -> 14.sp
        compact -> 14.sp
        else -> 22.sp
    }
    val nameSize = when {
        isOnBoard -> 10.sp
        compact -> 14.sp
        else -> 14.sp
    }
    val nameLineHeight = if (compact) 16.sp else null
    val topPad = if (isOnBoard) 4.dp else 10.dp
    val bottomPad = if (isOnBoard) 4.dp else 10.dp
    val startPad = if (isOnBoard) 4.dp else 10.dp
    val endPad = if (isOnBoard) 4.dp else 10.dp
    val nameHorizontalPad = when {
        isOnBoard -> 20.dp
        compact -> 30.dp
        else -> 28.dp
    }
    val nameVerticalPad = if (isOnBoard) 10.dp else 0.dp

    val gradient = when (card.rarity) {
        CardRarity.EPIC -> Brush.verticalGradient(
            colors = listOf(CardGradientEpicStart, CardGradientEpicEnd)
        )
        CardRarity.RARE -> Brush.verticalGradient(
            colors = listOf(CardGradientRareStart, CardGradientRareEnd)
        )
        CardRarity.COMMON -> Brush.verticalGradient(
            colors = listOf(CardGradientCommonStart, CardGradientCommonEnd)
        )
        CardRarity.LEGENDARY -> Brush.verticalGradient(
            colors = listOf(CardGradientLegendaryStart, CardGradientLegendaryEnd)
        )
    }

    val showDecorations = !isOnBoard && !compact
    val isLegendaryDecorated = showDecorations && card.rarity == CardRarity.LEGENDARY

    // Run infinite transition only when card is selected to avoid BLASTBufferQueue overflow
    // (many cards with infinite animations exhaust graphics buffers)
    val (shimmerOffset, legendaryGlowAlpha) = if (isSelected && showDecorations) {
        val infiniteTransition = rememberInfiniteTransition(label = "cardEffects")
        val s by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2500),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmerOffset"
        )
        val l by infiniteTransition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(800),
                repeatMode = RepeatMode.Reverse
            ),
            label = "legendaryGlow"
        )
        Pair(s, l)
    } else {
        Pair(0.5f, 0.85f)
    }

    val rarityGlowColor = if (showDecorations) when (card.rarity) {
        CardRarity.RARE -> RarityBadgeRare.copy(alpha = 0.4f)
        CardRarity.EPIC -> RarityBadgeEpic.copy(alpha = 0.4f)
        CardRarity.LEGENDARY -> RarityBadgeLegendary.copy(alpha = legendaryGlowAlpha)
        CardRarity.COMMON -> null
    } else null

    val cardModifier = modifier
        .then(
            when {
                isOnBoard -> Modifier
                compact -> Modifier
                else -> Modifier.aspectRatio(0.72f)
            }
        )
        .scale(scale)
        .then(if (offsetY != 0f) Modifier.offset(y = offsetY.dp) else Modifier)
        .then(if (onClick != null && !card.isLocked) Modifier.clickable { onClick() } else Modifier)
        .then(
            if (isSelected) Modifier.border(3.dp, PrimaryYellow, RoundedCornerShape(18.dp))
            else Modifier
        )

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .then(
                    if (rarityGlowColor != null) Modifier.border(
                        width = if (isLegendaryDecorated) 2.dp else 1.dp,
                        color = rarityGlowColor,
                        shape = RoundedCornerShape(18.dp)
                    )
                    else Modifier
                )
        ) {
            CardArtwork(
                artworkUrl = card.artworkUrl,
                cardName = card.name,
                rarity = card.rarity,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                shape = RoundedCornerShape(18.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topPad, bottom = bottomPad, start = startPad, end = endPad)
            ) {
                if (!isOnBoard) {
                    RarityBadge(
                        rarity = card.rarity,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(22.dp)
                    )
                }
                Text(
                    text = "${card.top}",
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = topPad),
                    fontSize = numberSize,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${card.bottom}",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomPad),
                    fontSize = numberSize,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${card.left}",
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = startPad),
                    fontSize = numberSize,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${card.right}",
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = endPad),
                    fontSize = numberSize,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = card.name.uppercase(),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = nameHorizontalPad, vertical = nameVerticalPad),
                    fontSize = nameSize,
                    lineHeight = nameLineHeight ?: TextUnit.Unspecified,
                    maxLines = 2,
                    overflow = if (compact) TextOverflow.Clip else TextOverflow.Ellipsis,
                    letterSpacing = 1.sp,
                    color = TextPrimary.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
            if (card.isLocked) {
                LockedOverlay(modifier = Modifier.fillMaxSize())
            }
            if (isLegendaryDecorated) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = 400f * (shimmerOffset - 0.5f) * 2
                            alpha = 0.15f
                        }
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.4f),
                                    Color.Transparent
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(150f, 0f)
                            )
                        )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameCardPreview() {
    PRODFinalTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GameCard(
                card = DomainCard(
                    id = "tbank",
                    name = "T-BANK",
                    top = 9,
                    bottom = 2,
                    left = 4,
                    right = 9,
                    rarity = CardRarity.EPIC
                ),
                modifier = Modifier.fillMaxWidth(0.4f)
            )
            GameCard(
                card = DomainCard(
                    id = "gosuslugi",
                    name = "ГОСУСЛУГИ",
                    top = 1,
                    bottom = 1,
                    left = 1,
                    right = 1,
                    rarity = CardRarity.COMMON,
                    isLocked = true
                ),
                modifier = Modifier.fillMaxWidth(0.4f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GameCardCompactPreview() {
    PRODFinalTheme {
        GameCard(
            card = DomainCard(
                id = "sber",
                name = "Сбербанк",
                top = 8,
                bottom = 5,
                left = 6,
                right = 7,
                rarity = CardRarity.RARE
            ),
            modifier = Modifier.height(190.dp).aspectRatio(0.72f),
            compact = true
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GameCardOnBoardPreview() {
    PRODFinalTheme {
        GameCard(
            card = DomainCard(
                id = "yandex",
                name = "Яндекс",
                top = 9,
                bottom = 4,
                left = 5,
                right = 8,
                rarity = CardRarity.EPIC
            ),
            modifier = Modifier.size(90.dp, 130.dp),
            isOnBoard = true
        )
    }
}
