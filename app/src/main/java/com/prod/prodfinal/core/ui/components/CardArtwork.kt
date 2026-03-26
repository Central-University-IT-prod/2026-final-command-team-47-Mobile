package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.prod.prodfinal.core.design.theme.CardGradientCommonEnd
import com.prod.prodfinal.core.design.theme.CardGradientCommonStart
import com.prod.prodfinal.core.design.theme.CardGradientEpicEnd
import com.prod.prodfinal.core.design.theme.CardGradientEpicStart
import com.prod.prodfinal.core.design.theme.CardGradientLegendaryEnd
import com.prod.prodfinal.core.design.theme.CardGradientLegendaryStart
import com.prod.prodfinal.core.design.theme.CardGradientRareEnd
import com.prod.prodfinal.core.design.theme.CardGradientRareStart
import com.prod.prodfinal.domain.model.CardRarity

/**
 * Displays card artwork. When URL is null — only gradient background (no letter overlay).
 * When loading or error — minimal placeholder (gradient only).
 */
@Composable
fun CardArtwork(
    artworkUrl: String?,
    cardName: String,
    rarity: CardRarity,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    shape: androidx.compose.ui.graphics.Shape? = null,
    compact: Boolean = false
) {
    val gradient = when (rarity) {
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

    Box(
        modifier = modifier
            .then(if (shape != null) Modifier.clip(shape) else Modifier)
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        if (artworkUrl != null) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(artworkUrl)
                    .crossfade(true)
                    .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                    .build(),
                contentDescription = cardName,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        }
    }
}
