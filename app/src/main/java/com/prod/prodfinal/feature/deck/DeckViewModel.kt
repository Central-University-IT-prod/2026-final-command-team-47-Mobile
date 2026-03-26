package com.prod.prodfinal.feature.deck

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.Deck
import com.prod.prodfinal.domain.usecase.CreateDeckUseCase
import com.prod.prodfinal.domain.usecase.DeleteDeckUseCase
import com.prod.prodfinal.domain.usecase.GetCardsUseCase
import com.prod.prodfinal.domain.usecase.GetDeckUseCase
import com.prod.prodfinal.domain.usecase.GetDecksUseCase
import com.prod.prodfinal.domain.usecase.RefreshDecksUseCase
import com.prod.prodfinal.domain.usecase.SetActiveDeckUseCase
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.UpdateDeckUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val SAVE_INDICATOR_DURATION_MS = 1500L

data class DeckBuilderUiState(
    val decks: List<Deck> = emptyList(),
    val selectedDeckId: String? = null,
    val deckCards: List<Card> = emptyList(),
    val allCards: UiState<List<Card>> = UiState.Loading,
    val showSaved: Boolean = false
)

@HiltViewModel
class DeckViewModel @Inject constructor(
    private val getCardsUseCase: GetCardsUseCase,
    private val getDecksUseCase: GetDecksUseCase,
    private val refreshDecksUseCase: RefreshDecksUseCase,
    private val getDeckUseCase: GetDeckUseCase,
    private val updateDeckUseCase: UpdateDeckUseCase,
    private val createDeckUseCase: CreateDeckUseCase,
    private val deleteDeckUseCase: DeleteDeckUseCase,
    private val setActiveDeckUseCase: SetActiveDeckUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeckBuilderUiState())
    val uiState: StateFlow<DeckBuilderUiState> = _uiState.asStateFlow()

    private var autoSaveJob: Job? = null

    companion object {
        const val MAX_DECK_SIZE = 5
    }

    init {
        loadCards()
        refreshDecksUseCase()
        loadDecks()
    }

    fun loadCards() {
        viewModelScope.launch {
            getCardsUseCase()
                .onStart { _uiState.value = _uiState.value.copy(allCards = UiState.Loading) }
                .catch { e ->
                    debugLogger.log(
                        tag = "DeckViewModel",
                        message = buildString {
                            appendLine("loadCards error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _uiState.value = _uiState.value.copy(allCards = UiState.Error("load_failed"))
                }
                .collect { cards -> _uiState.value = _uiState.value.copy(allCards = UiState.Success(cards)) }
        }
    }

    fun loadDecks() {
        viewModelScope.launch {
            getDecksUseCase().collect { decks ->
                _uiState.value = _uiState.value.copy(decks = decks)
                val currentSelected = _uiState.value.selectedDeckId
                if (currentSelected == null || decks.none { it.id == currentSelected }) {
                    selectDeck(decks.firstOrNull()?.id)
                }
            }
        }
    }

    fun selectDeck(deckId: String?) {
        _uiState.value = _uiState.value.copy(selectedDeckId = deckId)
        if (deckId != null) {
            viewModelScope.launch {
                val deck = getDeckUseCase(deckId).first()
                _uiState.value = _uiState.value.copy(deckCards = deck?.cards ?: emptyList())
            }
        } else {
            _uiState.value = _uiState.value.copy(deckCards = emptyList())
        }
    }

    fun createDeck(name: String) {
        viewModelScope.launch {
            val id = createDeckUseCase(name)
            if (id.isNotEmpty()) selectDeck(id)
        }
    }

    fun deleteDeck(deckId: String) {
        deleteDeckUseCase(deckId)
        val newSelected = _uiState.value.decks
            .filter { it.id != deckId }
            .firstOrNull()?.id
        selectDeck(newSelected)
    }

    fun addCard(card: Card) {
        val current = _uiState.value.deckCards
        if (current.size >= MAX_DECK_SIZE || current.any { it.id == card.id }) return
        val newCards = current + card
        _uiState.value = _uiState.value.copy(deckCards = newCards)
        autoSave(newCards)
    }

    fun removeCard(cardId: String) {
        val newCards = _uiState.value.deckCards.filter { it.id != cardId }
        _uiState.value = _uiState.value.copy(deckCards = newCards)
        autoSave(newCards)
    }

    private fun autoSave(cards: List<Card>) {
        val deckId = _uiState.value.selectedDeckId ?: return
        val deck = _uiState.value.decks.find { it.id == deckId } ?: return
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            updateDeckUseCase(deckId, deck.name, cards.map { it.id })
            setActiveDeckUseCase(deckId)
            _uiState.value = _uiState.value.copy(showSaved = true)
            delay(SAVE_INDICATOR_DURATION_MS)
            _uiState.value = _uiState.value.copy(showSaved = false)
        }
    }

}
