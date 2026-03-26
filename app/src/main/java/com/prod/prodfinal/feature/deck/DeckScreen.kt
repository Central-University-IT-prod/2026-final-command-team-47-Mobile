package com.prod.prodfinal.feature.deck

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.Success
import com.prod.prodfinal.core.ui.components.DeckCardsRow
import com.prod.prodfinal.core.ui.components.DeckTab
import com.prod.prodfinal.core.ui.components.DeckTabAdd
import com.prod.prodfinal.core.ui.components.ErrorRetryView
import com.prod.prodfinal.core.ui.components.GameCard
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.ShimmerCard
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Deck

@Composable
fun DeckScreen(
    viewModel: DeckViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var deckToDelete by remember { mutableStateOf<Deck?>(null) }

    deckToDelete?.let { deck ->
        AlertDialog(
            onDismissRequest = { deckToDelete = null },
            title = { Text("Удалить колоду?") },
            text = { Text("Колода «${deck.name}» будет удалена безвозвратно.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDeck(deck.id)
                        deckToDelete = null
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deckToDelete = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        topBar = {
            GameTopBar(
                title = "Моя колода",
                onNavigateBack = null,
                actions = {
                    AnimatedVisibility(
                        visible = uiState.showSaved,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Success
                            )
                            Text(
                                text = " Сохранено",
                                style = MaterialTheme.typography.labelMedium,
                                color = Success
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 0.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Deck tabs row — use a regular Row with horizontalScroll (few decks, no need for LazyRow)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.decks.forEach { deck ->
                            DeckTab(
                                deck = deck,
                                isSelected = deck.id == uiState.selectedDeckId,
                                onClick = { viewModel.selectDeck(deck.id) },
                                onLongClick = { deckToDelete = deck }
                            )
                        }
                    }
                    DeckTabAdd(onClick = { viewModel.createDeck("Колода ${uiState.decks.size + 1}") })
                }
            }

            // Active deck cards slots
            item(span = { GridItemSpan(maxLineSpan) }) {
                DeckCardsRow(
                    deckCards = uiState.deckCards,
                    modifier = Modifier.padding(vertical = 8.dp),
                    onAddClick = null,
                    onRemoveClick = { viewModel.removeCard(it.id) }
                )
            }

            // Available cards section header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Доступные карты",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Cards or loading/error state
            when (val state = uiState.allCards) {
                is UiState.Loading -> {
                    items(List(8) { it }, key = { it }) { ShimmerCard() }
                }
                is UiState.Error -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ErrorRetryView(message = state.message, onRetry = { viewModel.loadCards() })
                    }
                }
                is UiState.Empty -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Добавь карточки из коллекции",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    val available = state.data
                        .filter { !it.isLocked }
                        .filter { card -> uiState.deckCards.none { it.id == card.id } }
                    items(available, key = { it.id }) { card ->
                        GameCard(card = card, onClick = { viewModel.addCard(card) })
                    }
                }
            }
        }
    }
}
