package com.prod.prodfinal.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.design.theme.RarityBadgeCommon
import com.prod.prodfinal.core.design.theme.RarityBadgeEpic
import com.prod.prodfinal.core.design.theme.RarityBadgeLegendary
import com.prod.prodfinal.core.design.theme.RarityBadgeRare
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun RarityBadge(
    rarity: CardRarity,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 22.dp
) {
    val color = when (rarity) {
        CardRarity.COMMON -> RarityBadgeCommon
        CardRarity.RARE -> RarityBadgeRare
        CardRarity.EPIC -> RarityBadgeEpic
        CardRarity.LEGENDARY -> RarityBadgeLegendary
    }
    val letter = rarity.displayName.first().toString()
    Box(
        modifier = modifier
            .size(size)
            .clip(MaterialTheme.shapes.small)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RarityBadgePreview() {
    PRODFinalTheme {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RarityBadge(CardRarity.COMMON)
            RarityBadge(CardRarity.RARE)
            RarityBadge(CardRarity.EPIC)
            RarityBadge(CardRarity.LEGENDARY)
        }
    }
}
