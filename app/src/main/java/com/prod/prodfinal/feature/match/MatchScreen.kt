package com.prod.prodfinal.feature.match

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import androidx.hilt.navigation.compose.hiltViewModel
import com.prod.prodfinal.core.design.theme.DarkBackground
import com.prod.prodfinal.core.design.theme.EnemyRed
import com.prod.prodfinal.core.design.theme.PrimaryYellow
import com.prod.prodfinal.core.design.theme.TextPrimary
import com.prod.prodfinal.core.ui.components.GameBoard
import com.prod.prodfinal.core.ui.components.PlayerHand
import com.prod.prodfinal.core.ui.components.GameButton
import com.prod.prodfinal.core.ui.components.GameTopBar
import com.prod.prodfinal.core.ui.components.LoadingIndicator
import com.prod.prodfinal.core.ui.components.ScoreBadge
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchResultVerdict
import com.prod.prodfinal.domain.model.MatchStatus

private const val RESULT_NAVIGATION_DELAY_MS = 2600L

@Composable
fun MatchScreen(
    onNavigateToResult: (Boolean, Int, Int) -> Unit,
    onNoMatch: () -> Unit = {},
    viewModel: MatchViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Покинуть матч?") },
            text = { Text("Вы уверены? Матч будет засчитан как поражение.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        viewModel.cancelMatch()
                        // Navigation happens via observeMatchState emitting null -> UiState.Empty -> LaunchedEffect
                    }
                ) {
                    Text("Покинуть", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    val matchState by viewModel.matchState.collectAsStateWithLifecycle()
    val selectedCard by viewModel.selectedCard.collectAsStateWithLifecycle()
    val capturedCells by viewModel.capturedCells.collectAsStateWithLifecycle()
    val isBotThinking by viewModel.isBotThinking.collectAsStateWithLifecycle()
    val isPlayerTurn by viewModel.isPlayerTurn.collectAsStateWithLifecycle()

    val matchTitle = when (val s = matchState) {
        is UiState.Success -> {
            val name = when {
                s.data.opponentName.equals("BotPlayer", ignoreCase = true) -> "Бот"
                s.data.opponentName.isBlank() -> "Противник"
                else -> s.data.opponentName
            }
            "Матч против $name"
        }
        else -> "Матч"
    }
    Scaffold(
        topBar = { GameTopBar(title = matchTitle, onNavigateBack = null) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = matchState) {
                is UiState.Empty -> {
                    LaunchedEffect(state) {
                        snackbarHostState.showSnackbar("Матч не найден")
                        onNoMatch()
                    }
                    LoadingIndicator()
                }
                is UiState.Loading -> LoadingIndicator()
                is UiState.Error -> {
                    LaunchedEffect(state) {
                        snackbarHostState.showSnackbar(state.message.ifBlank { "Ошибка матча" })
                        onNoMatch()
                    }
                    LoadingIndicator()
                }
                is UiState.Success -> {
                    val ms = state.data
                    if (ms.status == MatchStatus.FINISHED) {
                        LaunchedEffect(ms.status) {
                            // 600ms for capture flash animation + 2000ms result display before navigating
                            delay(RESULT_NAVIGATION_DELAY_MS)
                            val won = when (ms.resultVerdict) {
                                MatchResultVerdict.PLAYER1_WIN -> ms.isCurrentPlayerPlayer1
                                MatchResultVerdict.PLAYER2_WIN -> !ms.isCurrentPlayerPlayer1
                                else -> ms.playerScore > ms.enemyScore
                            }
                            onNavigateToResult(won, ms.playerScore, ms.enemyScore)
                        }
                    }
                    MatchContent(
                        matchState = ms,
                        selectedCardId = selectedCard?.id,
                        capturedCells = capturedCells,
                        isBotThinking = isBotThinking,
                        isPlayerTurn = isPlayerTurn,
                        onSelectCard = { viewModel.selectCard(it) },
                        onCellClick = { r, c ->
                            if (isPlayerTurn) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.placeCard(r, c)
                            }
                        },
                        onDropCard = { r, c, cardId ->
                            if (isPlayerTurn) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.placeCardById(cardId, r, c)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchContent(
    matchState: MatchState,
    selectedCardId: String?,
    capturedCells: Set<Pair<Int, Int>>,
    isBotThinking: Boolean,
    isPlayerTurn: Boolean,
    onSelectCard: (com.prod.prodfinal.domain.model.Card) -> Unit,
    onCellClick: (Int, Int) -> Unit,
    onDropCard: (Int, Int, String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var draggingCardId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartInRoot by remember { mutableStateOf(Offset.Zero) }
    var contentPositionInRoot by remember { mutableStateOf(Offset.Zero) }
    val cardBoundsMap = remember { mutableStateMapOf<String, Rect>() }
    val cellBoundsMap = remember { mutableStateMapOf<Pair<Int, Int>, Rect>() }
    val density = LocalDensity.current

    // Haptic feedback when captures happen
    LaunchedEffect(capturedCells) {
        if (capturedCells.isNotEmpty()) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(matchState.playerHand) {
        val handIds = matchState.playerHand.map { it.id }.toSet()
        cardBoundsMap.keys.removeAll { it !in handIds }
    }

    fun findCellAt(positionInRoot: Offset): Pair<Int, Int>? {
        return cellBoundsMap.entries
            .firstOrNull { (_, bounds) -> bounds.contains(positionInRoot) }
            ?.key
    }

    // Turn indicator animation
    val turnColor = if (isPlayerTurn) PrimaryYellow else EnemyRed
    val infiniteTransition = rememberInfiniteTransition(label = "turnPulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .onGloballyPositioned { contentPositionInRoot = it.positionInRoot() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Turn indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(turnColor.copy(alpha = dotAlpha), CircleShape)
                )
                Text(
                    text = if (isPlayerTurn) "Ваш ход" else "Ход соперника",
                    color = turnColor,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            if (matchState.activeModifiers.isNotEmpty()) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    matchState.activeModifiers.forEach { mod ->
                        val label = when (mod.uppercase()) {
                            "PLUS" -> "Плюс"
                            "COMBO" -> "Комбо"
                            "ELEMENTAL" -> "Элементальный"
                            else -> mod
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryYellow,
                            modifier = Modifier
                                .background(
                                    PrimaryYellow.copy(alpha = 0.2f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ScoreBadge(label = "Вы", value = "${matchState.playerScore}")
                ScoreBadge(label = matchState.opponentName, value = "${matchState.enemyScore}", color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Board with bot thinking overlay
            Box {
                GameBoard(
                    board = matchState.board,
                    matchState = matchState,
                    selectedCardId = selectedCardId,
                    capturedCells = capturedCells,
                    onCellClick = onCellClick,
                    onDropCard = onDropCard,
                    cellBoundsMap = cellBoundsMap
                )
                if (isBotThinking) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(DarkBackground.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = PrimaryYellow,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Соперник думает...",
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Выберите карту:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start).padding(horizontal = 8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            PlayerHand(
                cards = matchState.playerHand,
                selectedCardId = selectedCardId,
                onCardClick = onSelectCard,
                isDraggable = true,
                draggingCardId = draggingCardId,
                cardBoundsMap = cardBoundsMap,
                onDragStart = { cardId, positionInRoot ->
                    if (isPlayerTurn) {
                        draggingCardId = cardId
                        dragStartInRoot = positionInRoot
                        dragOffset = Offset.Zero
                    }
                },
                onDrag = { delta -> dragOffset += delta },
                onDragEnd = {
                    val cell = findCellAt(dragStartInRoot + dragOffset)
                    if (cell != null && draggingCardId != null && matchState.board.isEmpty(cell.first, cell.second)) {
                        onDropCard(cell.first, cell.second, draggingCardId!!)
                    }
                    draggingCardId = null
                    dragOffset = Offset.Zero
                },
                interactionEnabled = isPlayerTurn
            )
        }

        if (draggingCardId != null) {
            val card = matchState.playerHand.find { it.id == draggingCardId }
            if (card != null) {
                val liftOffsetPx = with(density) { 40.dp.toPx() }
                val relX = dragStartInRoot.x - contentPositionInRoot.x + dragOffset.x
                val relY = dragStartInRoot.y - contentPositionInRoot.y + dragOffset.y - liftOffsetPx
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset { IntOffset(relX.roundToInt(), relY.roundToInt()) }
                        .padding(8.dp)
                ) {
                    com.prod.prodfinal.core.ui.components.GameCard(
                        card = card,
                        modifier = Modifier.size(100.dp, 140.dp),
                        compact = true,
                        onClick = null
                    )
                }
            }
        }
    }
}
