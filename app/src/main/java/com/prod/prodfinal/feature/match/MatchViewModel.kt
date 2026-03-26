package com.prod.prodfinal.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.GameBoard
import com.prod.prodfinal.domain.model.MatchState
import com.prod.prodfinal.domain.model.MatchStatus
import com.prod.prodfinal.domain.usecase.GetLastMatchIdUseCase
import com.prod.prodfinal.domain.usecase.MakeBotMoveUseCase
import com.prod.prodfinal.domain.usecase.MakeMoveUseCase
import com.prod.prodfinal.domain.usecase.RefreshMatchStateUseCase
import com.prod.prodfinal.domain.usecase.ResumeMatchUseCase
import com.prod.prodfinal.domain.usecase.ResetMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

// How long the yellow capture-flash stays visible before fading out.
private const val CAPTURED_CELLS_CLEAR_DELAY_MS = 600L

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val observeMatchStateUseCase: com.prod.prodfinal.domain.usecase.ObserveMatchStateUseCase,
    private val makeMoveUseCase: MakeMoveUseCase,
    private val makeBotMoveUseCase: MakeBotMoveUseCase,
    private val refreshMatchStateUseCase: RefreshMatchStateUseCase,
    private val getLastMatchIdUseCase: GetLastMatchIdUseCase,
    private val resumeMatchUseCase: ResumeMatchUseCase,
    private val resetMatchUseCase: ResetMatchUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private var hasTriedResume = false
    private var pvpPollingJob: Job? = null

    private val _matchState = MutableStateFlow<UiState<MatchState>>(UiState.Loading)
    val matchState: StateFlow<UiState<MatchState>> = _matchState.asStateFlow()

    private val _selectedCard = MutableStateFlow<Card?>(null)
    val selectedCard: StateFlow<Card?> = _selectedCard.asStateFlow()

    private val _capturedCells = MutableStateFlow<Set<Pair<Int, Int>>>(emptySet())
    val capturedCells: StateFlow<Set<Pair<Int, Int>>> = _capturedCells.asStateFlow()

    private val _isBotThinking = MutableStateFlow(false)
    val isBotThinking: StateFlow<Boolean> = _isBotThinking.asStateFlow()

    /** Blocks concurrent moves — prevents double-tap and stale-state 400s. */
    private val _isMoveInProgress = MutableStateFlow(false)
    val isMoveInProgress: StateFlow<Boolean> = _isMoveInProgress.asStateFlow()

    /** Timestamp of last local move; used to ignore stale PvP poll results that would revert optimistic hand. */
    private var lastMoveTimestampMs: Long = 0

    val isPlayerTurn: StateFlow<Boolean> = combine(
        _matchState,
        _isBotThinking,
        _isMoveInProgress
    ) { state, botThinking, moveInProgress ->
        if (botThinking || moveInProgress) false
        else when (val s = state) {
            is UiState.Success -> s.data.status == MatchStatus.IN_PROGRESS &&
                (s.data.opponentName == "BotPlayer" || s.data.isMyTurn)
            else -> false
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        viewModelScope.launch {
            observeMatchStateUseCase()
                .collect { state ->
                    when (state) {
                        null -> {
                            if (!hasTriedResume) {
                                hasTriedResume = true
                                val matchId = getLastMatchIdUseCase()
                                if (matchId != null) {
                                    startPvpPolling(matchId)
                                }
                            }
                            _matchState.value = UiState.Empty
                        }
                        else -> {
                            // Ignore stale PvP poll: if we recently made a move and incoming state has
                            // more cards in hand than current, server hasn't processed our move yet
                            val current = (_matchState.value as? UiState.Success)?.data
                            if (state.opponentName != "BotPlayer" &&
                                current != null &&
                                System.currentTimeMillis() - lastMoveTimestampMs < 3000L &&
                                state.playerHand.size > current.playerHand.size
                            ) {
                                return@collect
                            }
                            _matchState.value = UiState.Success(state)
                            // Start continuous polling for PvP matches so opponent moves are received
                            if (state.opponentName != "BotPlayer" &&
                                state.status == MatchStatus.IN_PROGRESS &&
                                pvpPollingJob?.isActive != true
                            ) {
                                startPvpPolling(state.matchIdRaw)
                            }
                            if (state.status == MatchStatus.FINISHED) {
                                pvpPollingJob?.cancel()
                            }
                        }
                    }
                }
        }
    }

    private fun startPvpPolling(matchId: String) {
        pvpPollingJob?.cancel()
        pvpPollingJob = viewModelScope.launch {
            try {
                resumeMatchUseCase(matchId).collect { /* _matchState updated via repository */ }
            } catch (e: Exception) {
                debugLogger.log(tag = "MatchViewModel", message = "pvpPolling failed: ${e.message}")
            }
        }
    }

    fun selectCard(card: Card) {
        _selectedCard.value = card
    }

    fun placeCard(row: Int, col: Int) {
        val card = _selectedCard.value ?: return
        placeCardById(card.id, row, col)
    }

    fun placeCardById(cardId: String, row: Int, col: Int) {
        if (!isPlayerTurn.value) {
            debugLogger.log(tag = "MatchViewModel", message = "placeCardById ignored: not player's turn")
            return
        }
        val current = (_matchState.value as? UiState.Success)?.data ?: return
        if (current.status != MatchStatus.IN_PROGRESS) return
        if (!current.board.isEmpty(row, col)) return
        val card = current.playerHand.find { it.id == cardId } ?: return

        viewModelScope.launch {
            _isMoveInProgress.value = true
            try {
                // For PvP: refresh state before move to reduce stale-state 400s
                var stateToUse = current
                if (current.opponentName != "BotPlayer") {
                    val refreshed = refreshMatchStateUseCase()
                    if (refreshed != null) {
                        stateToUse = refreshed
                        _matchState.value = UiState.Success(refreshed)
                        // Re-validate after refresh — cell or hand may have changed
                        if (!refreshed.board.isEmpty(row, col) ||
                            refreshed.playerHand.none { it.id == cardId }
                        ) {
                            return@launch
                        }
                    }
                }
                // STEP 1: Apply player move and update UI immediately — no delay
                val stateAfterPlayer = makeMoveUseCase(card.id, row, col, stateToUse.playerHand)
                lastMoveTimestampMs = System.currentTimeMillis()
                _matchState.value = UiState.Success(stateAfterPlayer)
                _selectedCard.value = null

                // Highlight cells captured by the player this turn
                val playerCaptures = diffCaptures(stateToUse.board, stateAfterPlayer.board)
                if (playerCaptures.isNotEmpty()) {
                    _capturedCells.value = playerCaptures
                    launch { delay(CAPTURED_CELLS_CLEAR_DELAY_MS); _capturedCells.value = emptySet() }
                }

                // STEP 2: Check if game is over after player move
                if (stateAfterPlayer.status == MatchStatus.FINISHED) return@launch

                // For PvP: opponent's move comes from observeMatchState polling.
                // For bot (local or backend): trigger bot move. Local bot executes it; backend returns state unchanged.
                if (stateAfterPlayer.opponentName == "BotPlayer") {
                    _isBotThinking.value = true
                    val stateAfterBot = makeBotMoveUseCase(stateAfterPlayer)
                    _matchState.value = UiState.Success(stateAfterBot)
                    _isBotThinking.value = false
                    val botCaptures = diffCaptures(stateAfterPlayer.board, stateAfterBot.board)
                    if (botCaptures.isNotEmpty()) {
                        _capturedCells.value = botCaptures
                        launch { delay(CAPTURED_CELLS_CLEAR_DELAY_MS); _capturedCells.value = emptySet() }
                    }
                }
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "MatchViewModel",
                    message = buildString {
                        appendLine("placeCard error: ${e.message}")
                        appendLine("Cause: ${e.cause?.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
                _isBotThinking.value = false
                _matchState.value = UiState.Error(
                    e.message?.takeIf { it.length < 120 } ?: "Произошла ошибка матча. Попробуйте снова."
                )
            } finally {
                _isMoveInProgress.value = false
            }
        }
    }

    /**
     * Returns coordinates of cells where ownership changed between [oldBoard] and [newBoard].
     * Detects captures (both newly placed cards that displace an opponent, and ownership flips
     * caused by capture chains). A cell is included only when a card already existed in [oldBoard]
     * and its [BoardCell.ownerId] differs in [newBoard] — new placements are not highlighted here.
     */
    fun cancelMatch() {
        viewModelScope.launch {
            try {
                resetMatchUseCase()
            } catch (e: Exception) {
                debugLogger.log(tag = "MatchViewModel", message = "cancelMatch error: ${e.message}")
            }
        }
    }

    private fun diffCaptures(oldBoard: GameBoard, newBoard: GameBoard): Set<Pair<Int, Int>> {
        val captures = mutableSetOf<Pair<Int, Int>>()
        for (r in 0..2) {
            for (c in 0..2) {
                val oldCell = oldBoard.getCell(r, c)
                val newCell = newBoard.getCell(r, c)
                if (oldCell.card != null && newCell.card != null && oldCell.ownerId != newCell.ownerId) {
                    captures.add(r to c)
                }
            }
        }
        return captures
    }
}
