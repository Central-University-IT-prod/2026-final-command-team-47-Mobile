package com.prod.prodfinal.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.preferences.PlayerPreferences
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.model.MatchMode
import com.prod.prodfinal.domain.usecase.CancelMatchmakingUseCase
import com.prod.prodfinal.domain.usecase.GetDeckUseCase
import com.prod.prodfinal.domain.usecase.GetDecksUseCase
import com.prod.prodfinal.domain.usecase.SetActiveDeckUseCase
import com.prod.prodfinal.domain.usecase.StartMatchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class MatchSearchState {
    data object Idle : MatchSearchState()
    data object Searching : MatchSearchState()
    data object MatchFound : MatchSearchState()
    data object StartBotMatch : MatchSearchState()
    data class Error(val message: String) : MatchSearchState()
}

data class MatchHomeUiState(
    val decks: List<Deck> = emptyList(),
    val activeDeck: Deck? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class MatchHomeViewModel @Inject constructor(
    private val getDecksUseCase: GetDecksUseCase,
    private val getDeckUseCase: GetDeckUseCase,
    private val setActiveDeckUseCase: SetActiveDeckUseCase,
    private val startMatchUseCase: StartMatchUseCase,
    private val cancelMatchmakingUseCase: CancelMatchmakingUseCase,
    private val playerPreferences: PlayerPreferences,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchHomeUiState())
    val uiState: StateFlow<MatchHomeUiState> = _uiState.asStateFlow()

    private val _searchState = MutableStateFlow<MatchSearchState>(MatchSearchState.Idle)
    val searchState: StateFlow<MatchSearchState> = _searchState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadDecks()
    }

    private fun loadDecks() {
        viewModelScope.launch {
            try {
                kotlinx.coroutines.flow.combine(
                    getDecksUseCase(),
                    getDeckUseCase.getActiveDeck()
                ) { decks, activeDeck ->
                    MatchHomeUiState(decks = decks, activeDeck = activeDeck, isLoading = false)
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = "loadDecks error: ${e.message}\n${e.stackTraceToString()}"
                )
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun selectDeck(deckId: String) {
        viewModelScope.launch {
            try {
                setActiveDeckUseCase(deckId)
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = "selectDeck error: ${e.message}"
                )
            }
        }
    }

    fun findOpponent() {
        if (_searchState.value is MatchSearchState.Searching) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val deck = getDeckUseCase.getActiveDeck().first()
            if (deck.cards.size < 5) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = "findOpponent: deck has ${deck.cards.size} cards, need 5"
                )
                return@launch
            }
            _searchState.value = MatchSearchState.Searching
            try {
                var firstMatchReceived = false
                startMatchUseCase(deck.cards, MatchMode.NORMAL).collect { matchState ->
                    if (!firstMatchReceived) {
                        firstMatchReceived = true
                        debugLogger.log("Match found: ${matchState.matchId}", "MatchHomeViewModel")
                        _searchState.value = MatchSearchState.MatchFound
                    }
                }
            } catch (e: CancellationException) {
                _searchState.value = MatchSearchState.Idle
                throw e
            } catch (e: IllegalStateException) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = "findOpponent: ${e.message}"
                )
                _searchState.value = MatchSearchState.Idle
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = buildString {
                        appendLine("findOpponent error: ${e.message}")
                        appendLine("Cause: ${e.cause?.message}")
                        appendLine("Stack: ${e.stackTraceToString()}")
                    }
                )
                _searchState.value = MatchSearchState.Error(
                    e.message?.take(100) ?: "Не удалось найти соперника. Проверьте подключение к интернету."
                )
            }
        }
    }

    fun cancelSearch() {
        searchJob?.cancel()
        viewModelScope.launch {
            try {
                cancelMatchmakingUseCase()
            } catch (_: Exception) { }
        }
        _searchState.value = MatchSearchState.Idle
    }

    fun resetSearchState() {
        _searchState.value = MatchSearchState.Idle
    }

    fun startBotMatch(difficulty: BotDifficulty, matchType: MatchMode) {
        if (_searchState.value is MatchSearchState.Searching) return
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val deck = getDeckUseCase.getActiveDeck().first()
            if (deck.cards.size < 5) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = "startBotMatch: deck has ${deck.cards.size} cards, need 5"
                )
                return@launch
            }
            _searchState.value = MatchSearchState.Searching
            try {
                var firstMatchReceived = false
                startMatchUseCase(
                    deck.cards,
                    matchType,
                    vsBot = true,
                    difficulty = difficulty.apiValue
                ).collect { matchState ->
                    if (!firstMatchReceived) {
                        firstMatchReceived = true
                        debugLogger.log("Bot match found: ${matchState.matchId}", "MatchHomeViewModel")
                        _searchState.value = MatchSearchState.MatchFound
                    }
                }
            } catch (e: CancellationException) {
                _searchState.value = MatchSearchState.Idle
                throw e
            } catch (e: Exception) {
                debugLogger.log(
                    tag = "MatchHomeViewModel",
                    message = "startBotMatch error: ${e.message}"
                )
                _searchState.value = MatchSearchState.Error(
                    e.message?.take(100) ?: "Не удалось начать матч с ботом."
                )
            }
        }
    }
}

enum class BotDifficulty(val displayName: String, val apiValue: String) {
    EASY("Лёгкий", "easy"),
    NORMAL("Средний", "normal"),
    HARD("Сложный", "hard")
}
