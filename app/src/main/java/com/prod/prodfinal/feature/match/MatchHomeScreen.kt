package com.prod.prodfinal.feature.match

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prod.prodfinal.core.design.theme.CardGradientEpicEnd
import com.prod.prodfinal.core.design.theme.CardGradientEpicStart
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.NavyLight
import com.prod.prodfinal.core.design.theme.PRODFinalTheme
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.core.design.theme.TextSecondary
import com.prod.prodfinal.core.design.theme.Warning
import com.prod.prodfinal.core.ui.components.DeckCardsRow
import com.prod.prodfinal.core.ui.components.DeckTab
import com.prod.prodfinal.core.ui.components.ShimmerBox
import com.prod.prodfinal.domain.model.MatchMode

@Preview(showBackground = true)
@Composable
private fun MatchHomeScreenPreview() {
    PRODFinalTheme {
        MatchHomeScreen(onNavigateToMatch = { }, fromTutorial = false)
    }
}

@Composable
fun MatchHomeScreen(
    onNavigateToMatch: () -> Unit,
    onNavigateToTutorial: () -> Unit = {},
    onNavigateToDeck: () -> Unit = {},
    fromTutorial: Boolean = false,
    modifier: Modifier = Modifier,
    viewModel: MatchHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()

    // Auto-start bot match when coming from tutorial (wait for deck to load)
    LaunchedEffect(fromTutorial, uiState.activeDeck, uiState.isLoading, searchState) {
        if (fromTutorial && !uiState.isLoading && uiState.activeDeck != null && uiState.activeDeck!!.cards.size >= 5 &&
            searchState !is MatchSearchState.Searching && searchState !is MatchSearchState.MatchFound
        ) {
            viewModel.startBotMatch(BotDifficulty.EASY, MatchMode.NORMAL)
        }
    }

    // Navigate when match is ready
    LaunchedEffect(searchState) {
        when (searchState) {
            is MatchSearchState.MatchFound -> onNavigateToMatch()
            else -> {}
        }
    }

    val isSearching = searchState is MatchSearchState.Searching
    val searchError = (searchState as? MatchSearchState.Error)?.message
    var showBotSettingsDialog by remember { mutableStateOf(false) }

    // Show error with retry
    if (searchError != null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DarkBackground)
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
            Text(
                text = searchError,
                style = MaterialTheme.typography.bodyMedium,
                color = Warning,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            GlowButton(
                text = "Повторить",
                onClick = { viewModel.resetSearchState(); viewModel.findOpponent() }
            )
            }
        }
        return
    }

    // Full-screen overlay when fromTutorial and searching
    if (fromTutorial && isSearching) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(DarkBackground)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MatchmakingPulse(modifier = Modifier.size(64.dp))
                Text(
                    text = "Подготовка матча...",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryYellow
                )
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
    ) {
        IconButton(
            onClick = onNavigateToTutorial,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Как играть",
                tint = TextSecondary
            )
        }
        FloatingCardsBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "MATCH",
                style = MaterialTheme.typography.displayLarge,
                color = PrimaryYellow,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            when {
                uiState.isLoading || uiState.activeDeck == null -> {
                    DeckPreviewSkeleton()
                    Spacer(Modifier.height(32.dp))
                }
                uiState.activeDeck != null -> {
                    DeckPreviewCard(
                        deck = uiState.activeDeck!!,
                        allDecks = uiState.decks,
                        onSelectDeck = { deckId -> viewModel.selectDeck(deckId) },
                        deckSelectionEnabled = !isSearching,
                        onNavigateToDeck = onNavigateToDeck
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }

            val deckSize = uiState.activeDeck?.cards?.size ?: 0
            val isDeckInvalid = deckSize < 5

            // Find match button — disabled when deck invalid or searching
            GlowButton(
                text = "Найти матч",
                onClick = { viewModel.findOpponent() },
                enabled = !isDeckInvalid && !isSearching
            )

            Spacer(Modifier.height(12.dp))

            // Play with bot button — visually disabled when deck invalid
            OutlinedButton(
                onClick = { showBotSettingsDialog = true },
                enabled = !isDeckInvalid && !isSearching,
                modifier = Modifier
                    .width(240.dp)
                    .alpha(if (isDeckInvalid || isSearching) 0.5f else 1f)
            ) {
                Text(
                    text = "Играть с ботом",
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryYellow
                )
            }

            // Inline search status — compact layout to stay on screen
            AnimatedVisibility(
                visible = isSearching,
                enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 2 },
                exit = fadeOut(tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MatchmakingPulse(modifier = Modifier.size(48.dp))
                    TextButton(
                        onClick = { viewModel.cancelSearch() },
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Отмена",
                            color = PrimaryYellow,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Deck invalid warning (empty or < 5 cards)
            if (isDeckInvalid && !isSearching) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (deckSize == 0) "Добавьте карты в колоду для игры" else "В колоде должно быть ровно 5 карт",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Warning,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(24.dp))
        }

        if (showBotSettingsDialog) {
            BotSettingsDialog(
                onDismiss = { showBotSettingsDialog = false },
                onStart = { difficulty ->
                    showBotSettingsDialog = false
                    viewModel.startBotMatch(difficulty, MatchMode.NORMAL)
                }
            )
        }
    }
}

@Composable
private fun BotSettingsDialog(
    onDismiss: () -> Unit,
    onStart: (BotDifficulty) -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(BotDifficulty.NORMAL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onStart(selectedDifficulty) }) {
                Text("Начать", color = PrimaryYellow)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = TextSecondary)
            }
        },
        title = { Text("Играть с ботом", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Сложность бота", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BotDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = selectedDifficulty == diff,
                            onClick = { selectedDifficulty = diff },
                            label = { Text(diff.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun DeckPreviewSkeleton() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavyLight),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShimmerBox(modifier = Modifier.width(120.dp).height(20.dp))
                ShimmerBox(modifier = Modifier.width(48.dp).height(16.dp))
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(5) {
                    ShimmerBox(modifier = Modifier.size(90.dp, 130.dp))
                }
            }
        }
    }
}

@Composable
fun DeckPreviewCard(
    deck: com.prod.prodfinal.domain.model.Deck,
    allDecks: List<com.prod.prodfinal.domain.model.Deck>,
    onSelectDeck: (String) -> Unit,
    deckSelectionEnabled: Boolean = true,
    onNavigateToDeck: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NavyLight),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = deck.name.ifBlank { "Колода" },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "${deck.cards.size}/5 карт",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(12.dp))
            DeckCardsRow(
                deckCards = deck.cards,
                onAddClick = if (deck.cards.size < 5) onNavigateToDeck else null,
                onRemoveClick = null
            )
            if (allDecks.size > 1) {
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allDecks, key = { it.id }) { d ->
                        DeckTab(
                            deck = d,
                            isSelected = d.id == deck.id,
                            onClick = { if (deckSelectionEnabled) onSelectDeck(d.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(100),
        label = "scale"
    )

    Box(
        modifier = modifier
            .width(240.dp)
            .height(60.dp)
            .graphicsLayer { shadowElevation = 8.dp.toPx() * glowAlpha }
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) PrimaryYellow else PrimaryYellow.copy(alpha = 0.4f))
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) { if (enabled) onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) Color.Black else Color.Black.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun FloatingCardsBackground() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cardPositions = listOf(
            Triple(0.1f, 0.15f, -3f),
            Triple(0.7f, 0.2f, 4f),
            Triple(0.2f, 0.80f, 2f),
            Triple(0.75f, 0.76f, -4f),
            Triple(0.5f, 0.4f, 1f)
        )

        cardPositions.forEachIndexed { index, (xFraction, yFraction, rotationOffset) ->
            val infiniteTransition = rememberInfiniteTransition(label = "floating$index")
            val phaseRotation by infiniteTransition.animateFloat(
                initialValue = -5f,
                targetValue = 5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(3500 + index * 200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "phaseRotation$index"
            )
            val phaseOffsetY by infiniteTransition.animateFloat(
                initialValue = -10f,
                targetValue = 10f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2800 + index * 300, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "phaseOffsetY$index"
            )

            val xOffset = (maxWidth.value * xFraction - 40).dp
            val yOffset = (maxHeight.value * yFraction - 56).dp

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = xOffset, y = yOffset)
            ) {
                DecorativeCard(
                    modifier = Modifier
                        .offset(y = phaseOffsetY.dp)
                        .rotate(phaseRotation + rotationOffset)
                        .alpha(0.22f)
                )
            }
        }
    }
}

@Composable
private fun DecorativeCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(80.dp, 112.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(CardGradientEpicStart, CardGradientEpicEnd)
                )
            )
    )
}

/**
 * Canvas-based radar/pulse animation — 3 concentric expanding circles in PrimaryYellow.
 * Each ring starts at a different phase (stagger delay).
 */
@Composable
private fun MatchmakingPulse(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "matchmakingPulse")
    val phase0 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse0"
    )
    val phase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse1"
    )
    val phase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse2"
    )

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val maxRadius = minOf(size.width, size.height) / 2f

        listOf(phase0, phase1, phase2).forEach { phase ->
            drawCircle(
                color = PrimaryYellow.copy(alpha = (1f - phase) * 0.5f),
                radius = maxRadius * phase,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
        }
    }
}
