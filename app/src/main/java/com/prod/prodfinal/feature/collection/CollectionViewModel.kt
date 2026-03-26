package com.prod.prodfinal.feature.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prod.prodfinal.core.util.UiState
import com.prod.prodfinal.domain.model.Card
import com.prod.prodfinal.domain.model.CardRarity
import com.prod.prodfinal.debug.DebugLogger
import com.prod.prodfinal.domain.usecase.GetCardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val getCardsUseCase: GetCardsUseCase,
    private val debugLogger: DebugLogger
) : ViewModel() {

    private val _cardsState = MutableStateFlow<UiState<List<Card>>>(UiState.Loading)
    val cardsState: StateFlow<UiState<List<Card>>> = _cardsState.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    enum class CollectionFilter { ALL, COMMON, RARE, EPIC, LEGENDARY, LOCKED }

    private val _selectedFilter = MutableStateFlow<CollectionFilter>(CollectionFilter.ALL)
    val selectedFilter: StateFlow<CollectionFilter> = _selectedFilter.asStateFlow()

    private var allCards: List<Card> = emptyList()
    private var displayedCards: List<Card> = emptyList()
    private var currentPage = 0
    private val pageSize = 20

    init {
        loadCards()
    }

    fun loadCards() {
        currentPage = 0
        displayedCards = emptyList()
        viewModelScope.launch {
            getCardsUseCase()
                .onStart { _cardsState.value = UiState.Loading }
                .catch { e ->
                    debugLogger.log(
                        tag = "CollectionViewModel",
                        message = buildString {
                            appendLine("loadCards error: ${e.message}")
                            appendLine("Stack: ${e.stackTraceToString()}")
                        }
                    )
                    _cardsState.value = UiState.Error("load_failed")
                }
                .collect { cards ->
                    allCards = cards
                    currentPage = 0
                    displayedCards = emptyList()
                    applyFilter()
                }
        }
    }

    fun loadMore() {
        if (_isLoadingMore.value) return
        val filtered = getFilteredCards()
        val nextPage = currentPage + 1
        val nextBatch = filtered.drop(nextPage * pageSize).take(pageSize)
        if (nextBatch.isEmpty()) return
        viewModelScope.launch {
            _isLoadingMore.value = true
            currentPage = nextPage
            displayedCards = displayedCards + nextBatch
            _cardsState.value = if (displayedCards.isEmpty()) UiState.Empty
                else UiState.Success(displayedCards)
            _isLoadingMore.value = false
        }
    }

    fun setFilter(filter: CollectionFilter) {
        _selectedFilter.value = filter
        applyFilter()
    }

    private fun getFilteredCards(): List<Card> = when (_selectedFilter.value) {
        CollectionFilter.ALL -> allCards
        CollectionFilter.COMMON -> allCards.filter { it.rarity == CardRarity.COMMON }
        CollectionFilter.RARE -> allCards.filter { it.rarity == CardRarity.RARE }
        CollectionFilter.EPIC -> allCards.filter { it.rarity == CardRarity.EPIC }
        CollectionFilter.LEGENDARY -> allCards.filter { it.rarity == CardRarity.LEGENDARY }
        CollectionFilter.LOCKED -> allCards.filter { it.isLocked }
    }

    private fun applyFilter() {
        currentPage = 0
        val filtered = getFilteredCards()
        displayedCards = filtered.take(pageSize)
        _cardsState.value = if (displayedCards.isEmpty()) UiState.Empty
            else UiState.Success(displayedCards)
    }
}
