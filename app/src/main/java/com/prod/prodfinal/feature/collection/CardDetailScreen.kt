package com.prod.prodfinal.feature.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.ui.components.CardArtwork
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.toColor
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Card

@Composable
fun CardDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: CardDetailViewModel = hiltViewModel()
) {
    val cardState by viewModel.cardState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { GameTopBar(title = "Карта", onNavigateBack = onNavigateBack) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        when (val state = cardState) {
            is UiState.Loading -> LoadingIndicator(modifier = Modifier.padding(paddingValues))
            is UiState.Error -> ErrorRetryView(message = state.message, onRetry = { viewModel.loadCard() }, modifier = Modifier.padding(paddingValues))
            is UiState.Empty -> ErrorRetryView(message = "Карта не найдена", onRetry = { viewModel.loadCard() }, modifier = Modifier.padding(paddingValues))
            is UiState.Success -> CardDetailContent(card = state.data, modifier = Modifier.padding(paddingValues))
        }
    }
}

@Composable
private fun CardDetailContent(card: Card, modifier: Modifier = Modifier) {
    val hasArtwork = !card.artworkUrl.isNullOrBlank()
    val rarityColor = card.rarity.toColor()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (hasArtwork) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
            ) {
                CardArtwork(
                    artworkUrl = card.artworkUrl,
                    cardName = card.name,
                    rarity = card.rarity,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    shape = RoundedCornerShape(0.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = card.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = card.rarity.name,
                style = MaterialTheme.typography.titleMedium,
                color = rarityColor,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .background(rarityColor.copy(alpha = 0.15f), MaterialTheme.shapes.large),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${card.top}",
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${card.bottom}",
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${card.left}",
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 20.dp),
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${card.right}",
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 20.dp),
                    fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = card.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = card.rarity.name,
                style = MaterialTheme.typography.titleMedium,
                color = rarityColor,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ID: ${card.id}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Описание",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "—",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        TextButton(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Продать (Скоро)")
        }
    }
}
