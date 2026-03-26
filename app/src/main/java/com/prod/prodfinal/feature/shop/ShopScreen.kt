package com.prod.prodfinal.feature.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.BoardBackground
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.ShimmerBox
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.BoosterPack
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity

@Composable
fun ShopScreen(
    onNavigateBack: () -> Unit,
    viewModel: ShopViewModel = hiltViewModel()
) {
    val packsState by viewModel.packsState.collectAsStateWithLifecycle()
    val purchaseState by viewModel.purchaseState.collectAsStateWithLifecycle()
    val playerCoins by viewModel.playerCoins.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        topBar = {
            GameTopBar(
                title = "Магазин",
                onNavigateBack = onNavigateBack,
                actions = {
                    Text(
                        text = "${playerCoins} монет",
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryYellow,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        when (val state = packsState) {
            is UiState.Loading -> LazyVerticalGrid(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(List(6) { it }, key = { it }) {
                    ShimmerBox(modifier = Modifier.fillMaxWidth().height(180.dp))
                }
            }
            is UiState.Error -> ErrorRetryView(
                message = state.message,
                onRetry = { viewModel.loadPacks() },
                modifier = Modifier.padding(paddingValues)
            )
            is UiState.Empty -> Column(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Нет доступных наборов", style = MaterialTheme.typography.bodyLarge)
            }
            is UiState.Success -> LazyVerticalGrid(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.data, key = { it.id }) { pack ->
                    BoosterPackCard(
                        pack = pack,
                        playerCoins = playerCoins,
                        isPurchasing = purchaseState is PurchaseState.Purchasing,
                        onPurchase = { viewModel.purchasePack(pack.id) }
                    )
                }
            }
        }
    }

    when (val ps = purchaseState) {
        is PurchaseState.Purchasing -> PackRevealDialog(cards = null, onDismiss = {})
        is PurchaseState.Success -> PackRevealDialog(cards = ps.cards, onDismiss = { viewModel.dismissPurchase() })
        is PurchaseState.Error -> PackRevealDialog(cards = emptyList(), onDismiss = { viewModel.dismissPurchase() })
        else -> Unit
    }
}

@Composable
private fun BoosterPackCard(
    pack: BoosterPack,
    playerCoins: Int,
    isPurchasing: Boolean,
    onPurchase: () -> Unit
) {
    val canAfford = playerCoins >= pack.price
    val bestRarity = pack.dropProbabilities.entries
        .filter { it.value > 0f }
        .maxByOrNull { rarityOrdinal(it.key) }?.key ?: CardRarity.COMMON

    val gradientColors = when (bestRarity) {
        CardRarity.LEGENDARY -> listOf(Color(0xFF2E1D00), Color(0xFF1A1000), Color(0xFF0D0A00))
        CardRarity.EPIC      -> listOf(Color(0xFF26134A), Color(0xFF160A30), Color(0xFF0C0618))
        CardRarity.RARE      -> listOf(Color(0xFF0F1E45), Color(0xFF091230), Color(0xFF06091A))
        CardRarity.COMMON    -> listOf(BoardBackground, DarkBackground)
    }
    val accentColor = rarityColor(bestRarity)
    val packEmoji = when (bestRarity) {
        CardRarity.LEGENDARY -> "👑"
        CardRarity.EPIC      -> "💎"
        CardRarity.RARE      -> "⭐"
        CardRarity.COMMON    -> "📦"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(gradientColors), RoundedCornerShape(16.dp))
                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Visual area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = packEmoji, fontSize = 38.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = pack.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Rarity badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentColor.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = rarityLabel(bestRarity),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "♦ ", fontSize = 14.sp, color = PrimaryYellow)
                    Text(
                        text = "${pack.price}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryYellow
                    )
                }
                if (!canAfford) {
                    Text(
                        text = "Недостаточно монет",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                GameButton(
                    text = "Купить",
                    onClick = onPurchase,
                    enabled = !isPurchasing && canAfford
                )
            }
        }
    }
}

@Composable
private fun PackRevealDialog(
    cards: List<Card>?,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = BoardBackground)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (cards == null) {
                    CircularProgressIndicator(color = PrimaryYellow)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Открываем набор...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else if (cards.isEmpty()) {
                    Text(
                        text = "Не удалось открыть набор",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    TextButton(onClick = onDismiss) { Text("Закрыть") }
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Success,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Получено карт: ${cards.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    cards.forEach { card ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(rarityColor(card.rarity))
                            )
                            Text(
                                text = "  ${card.name}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = rarityLabel(card.rarity),
                                style = MaterialTheme.typography.labelSmall,
                                color = rarityColor(card.rarity)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    GameButton(text = "Отлично!", onClick = onDismiss)
                }
            }
        }
    }
}

private fun rarityOrdinal(rarity: CardRarity) = when (rarity) {
    CardRarity.COMMON -> 0
    CardRarity.RARE -> 1
    CardRarity.EPIC -> 2
    CardRarity.LEGENDARY -> 3
}

private fun rarityLabel(rarity: CardRarity) = when (rarity) {
    CardRarity.COMMON -> "Обычная"
    CardRarity.RARE -> "Редкая"
    CardRarity.EPIC -> "Эпическая"
    CardRarity.LEGENDARY -> "Легендарная"
}

private fun rarityColor(rarity: CardRarity): Color = when (rarity) {
    CardRarity.COMMON -> Color(0xFF9E9E9E)
    CardRarity.RARE -> Color(0xFF2196F3)
    CardRarity.EPIC -> Color(0xFF9C27B0)
    CardRarity.LEGENDARY -> Color(0xFFFF9800)
}
